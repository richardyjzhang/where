<script setup lang="ts">
import { computed, h, onMounted, onUnmounted, ref, watch } from 'vue'
import {
  NButton,
  NCascader,
  NCard,
  NDataTable,
  NForm,
  NFormItem,
  NIcon,
  NImage,
  NInput,
  NInputNumber,
  NModal,
  NPopconfirm,
  NSelect,
  NSpace,
  NSpin,
  NTag,
  NUpload,
  useMessage,
} from 'naive-ui'
import type { CascaderOption, DataTableColumns, UploadCustomRequestOptions } from 'naive-ui'
import type { AxiosError } from 'axios'
import {
  createProductApi,
  deleteProductApi,
  listProductsApi,
  updateProductApi,
  type ProductItem,
  type ProductStatus,
  type ProductType,
} from '@/api/products'
import { listCategoryTreeApi, type CategoryTreeItem } from '@/api/categories'
import { COVER_UPLOAD_ACCEPT, isAllowedCoverUploadFile } from '@/utils/coverUpload'
import { coverImageSrc } from '@/utils/fileUrl'
import {
  AddOutline,
  CheckmarkOutline,
  CloseOutline,
  CreateOutline,
  OpenOutline,
  TrashOutline,
} from '@vicons/ionicons5'

const message = useMessage()

const PRODUCT_TYPE_OPTIONS: { label: string; value: ProductType }[] = [
  { label: '标准交付', value: 'STANDARD_DELIVERY' },
  { label: '项目案例', value: 'PROJECT_CASE' },
]

const PRODUCT_STATUS_OPTIONS: { label: string; value: ProductStatus }[] = [
  { label: '可用', value: 'AVAILABLE' },
  { label: '维护中', value: 'MAINTENANCE' },
]

function labelForType(t: ProductType) {
  return PRODUCT_TYPE_OPTIONS.find((o) => o.value === t)?.label ?? t
}

function labelForStatus(s: ProductStatus) {
  return PRODUCT_STATUS_OPTIONS.find((o) => o.value === s)?.label ?? s
}

const loading = ref(false)
const categoryTree = ref<CategoryTreeItem[]>([])
const rows = ref<ProductItem[]>([])

/** 表格顶部筛选：级联路径，空为不限 */
const filterCategoryPath = ref<number[] | null>(null)
const filterType = ref<ProductType | null>(null)
const filterStatus = ref<ProductStatus | null>(null)

const showModal = ref(false)
const editing = ref<ProductItem | null>(null)
const formCategoryPath = ref<number[] | null>(null)
const formName = ref('')
const formDescription = ref('')
/** 编辑时从服务端带回的封面 URL，仅用于展示（提交时以 pendingCoverFile / removeCover 为准） */
const serverCoverUrl = ref('')
const pendingCoverFile = ref<File | null>(null)
const coverBlobUrl = ref<string | null>(null)
const coverRemoved = ref(false)
const uploadResetKey = ref(0)
const formProductType = ref<ProductType>('STANDARD_DELIVERY')
const formStatus = ref<ProductStatus>('AVAILABLE')
const formUrl = ref('')
const formLoginInfo = ref('')
const formSortOrder = ref<number | null>(null)
const saving = ref(false)

const modalTitle = computed(() => (editing.value ? '编辑产品' : '新增产品'))

const displayCover = computed(
  () =>
    coverBlobUrl.value ||
    coverImageSrc(editing.value?.id ?? null, serverCoverUrl.value) ||
    '',
)

watch(pendingCoverFile, (f) => {
  if (coverBlobUrl.value) {
    URL.revokeObjectURL(coverBlobUrl.value)
    coverBlobUrl.value = null
  }
  if (f) {
    coverBlobUrl.value = URL.createObjectURL(f)
  }
})

onUnmounted(() => {
  if (coverBlobUrl.value) URL.revokeObjectURL(coverBlobUrl.value)
})

const cascaderOptions = computed<CascaderOption[]>(() =>
  categoryTree.value.map((root) => ({
    label: root.name ?? '(未命名)',
    value: root.id,
    children:
      root.children?.map((c) => ({
        label: c.name ?? '(未命名)',
        value: c.id,
      })) ?? undefined,
  })),
)

const pagination = ref({
  page: 1,
  pageSize: 10,
  showSizePicker: true,
  pageSizes: [10, 20, 50],
  onUpdatePage: (page: number) => {
    pagination.value.page = page
  },
  onUpdatePageSize: (pageSize: number) => {
    pagination.value.pageSize = pageSize
    pagination.value.page = 1
  },
})

/**
 * Naive UI Cascader 选中叶子时，value 可能是路径数组，也可能是单个 id（标量），需统一解析。
 */
function categoryIdFromPath(path: unknown): number | undefined {
  if (path == null) return undefined
  if (Array.isArray(path)) {
    if (path.length === 0) return undefined
    return coerceCategoryId(path[path.length - 1])
  }
  return coerceCategoryId(path as string | number)
}

function coerceCategoryId(v: unknown): number | undefined {
  if (v === null || v === undefined || v === '') return undefined
  const n = typeof v === 'number' ? v : Number(v)
  return Number.isFinite(n) ? n : undefined
}

function findPathForCategoryId(tree: CategoryTreeItem[], id: number): number[] | null {
  for (const root of tree) {
    if (root.id === id) return [root.id]
    for (const ch of root.children ?? []) {
      if (ch.id === id) return [root.id, ch.id]
    }
  }
  return null
}

function categoryDisplayName(categoryId: number | null): string {
  if (categoryId == null) return '—'
  for (const root of categoryTree.value) {
    if (root.id === categoryId) return root.name ?? '(未命名)'
    for (const ch of root.children ?? []) {
      if (ch.id === categoryId) {
        const rn = root.name ?? ''
        const cn = ch.name ?? ''
        return rn && cn ? `${rn} / ${cn}` : cn || rn || String(categoryId)
      }
    }
  }
  return String(categoryId)
}

async function loadCategories() {
  try {
    categoryTree.value = await listCategoryTreeApi()
  } catch (e) {
    message.error(extractErr(e))
  }
}

async function loadProducts() {
  loading.value = true
  try {
    const cid = categoryIdFromPath(filterCategoryPath.value)
    rows.value = await listProductsApi({
      categoryId: cid,
      type: filterType.value ?? undefined,
      status: filterStatus.value ?? undefined,
    })
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  formCategoryPath.value = null
  formName.value = ''
  formDescription.value = ''
  serverCoverUrl.value = ''
  pendingCoverFile.value = null
  coverRemoved.value = false
  uploadResetKey.value += 1
  formProductType.value = 'STANDARD_DELIVERY'
  formStatus.value = 'AVAILABLE'
  formUrl.value = ''
  formLoginInfo.value = ''
  formSortOrder.value = null
  showModal.value = true
}

function openEdit(row: ProductItem) {
  editing.value = row
  formCategoryPath.value = findPathForCategoryId(categoryTree.value, row.categoryId ?? 0)
  formName.value = row.name ?? ''
  formDescription.value = row.description ?? ''
  serverCoverUrl.value = row.coverImage ?? ''
  pendingCoverFile.value = null
  coverRemoved.value = false
  uploadResetKey.value += 1
  formProductType.value = row.productType
  formStatus.value = row.status
  formUrl.value = row.url ?? ''
  formLoginInfo.value = row.loginInfo ?? ''
  formSortOrder.value = row.sortOrder ?? null
  showModal.value = true
}

/** 仅本地暂存，与表单一并提交 */
function coverCustomRequest({ file, onFinish, onError }: UploadCustomRequestOptions) {
  const raw = file.file
  if (!raw) {
    onError()
    return
  }
  if (!isAllowedCoverUploadFile(raw)) {
    message.warning('封面仅支持 PNG、JPG、JPEG')
    onError()
    return
  }
  pendingCoverFile.value = raw
  coverRemoved.value = false
  onFinish()
}

function clearCover() {
  pendingCoverFile.value = null
  serverCoverUrl.value = ''
  coverRemoved.value = true
  uploadResetKey.value += 1
}

async function submitForm() {
  const name = formName.value.trim()
  if (!name) {
    message.warning('请输入名称')
    return
  }
  const cid = categoryIdFromPath(formCategoryPath.value)
  if (cid == null) {
    message.warning('请选择分类')
    return
  }
  if (pendingCoverFile.value && !isAllowedCoverUploadFile(pendingCoverFile.value)) {
    message.warning('封面仅支持 PNG、JPG、JPEG')
    return
  }
  saving.value = true
  try {
    const fields = {
      categoryId: cid,
      name,
      description: formDescription.value.trim() || null,
      productType: formProductType.value,
      status: formStatus.value,
      url: formUrl.value.trim() || null,
      loginInfo: formLoginInfo.value.trim() || null,
      sortOrder: formSortOrder.value,
    }
    if (editing.value) {
      await updateProductApi(editing.value.id, fields, {
        cover: pendingCoverFile.value ?? undefined,
        removeCover: coverRemoved.value && !pendingCoverFile.value,
      })
      message.success('已保存')
    } else {
      await createProductApi(fields, pendingCoverFile.value ?? undefined)
      message.success('已创建')
    }
    showModal.value = false
    await loadProducts()
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    saving.value = false
  }
}

async function onDelete(row: ProductItem) {
  try {
    await deleteProductApi(row.id)
    message.success('已删除')
    await loadProducts()
  } catch (e) {
    message.error(extractErr(e))
  }
}

function extractErr(e: unknown) {
  const ax = e as AxiosError<{ message?: string }>
  const d = ax.response?.data
  if (d && typeof d === 'object' && 'message' in d && typeof d.message === 'string') {
    return d.message
  }
  if (typeof ax.response?.data === 'string') return ax.response.data
  return '操作失败'
}

const columns = computed<DataTableColumns<ProductItem>>(() => [
  { title: '名称', key: 'name', ellipsis: { tooltip: true } },
  {
    title: '分类',
    key: 'categoryId',
    width: 200,
    ellipsis: { tooltip: true },
    render: (r) => categoryDisplayName(r.categoryId),
  },
  {
    title: '类型',
    key: 'productType',
    width: 110,
    render: (r) =>
      h(
        NTag,
        { size: 'small', round: true, type: r.productType === 'PROJECT_CASE' ? 'info' : 'success' },
        { default: () => labelForType(r.productType) },
      ),
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render: (r) =>
      h(
        NTag,
        {
          size: 'small',
          round: true,
          type: r.status === 'AVAILABLE' ? 'success' : 'warning',
        },
        { default: () => labelForStatus(r.status) },
      ),
  },
  {
    title: '登录信息',
    key: 'loginInfo',
    ellipsis: { tooltip: true },
    render: (r) => r.loginInfo ?? '—',
  },
  {
    title: '链接',
    key: 'url',
    ellipsis: { tooltip: true },
    render: (r) => {
      const u = r.url?.trim()
      if (!u) return '—'
      return h(
        NButton,
        {
          text: true,
          type: 'primary',
          tag: 'a',
          href: u,
          target: '_blank',
          rel: 'noopener noreferrer',
        },
        {
          default: () => u,
          icon: () => h(NIcon, { size: 14 }, () => h(OpenOutline)),
        },
      )
    },
  },
  {
    title: '排序',
    key: 'sortOrder',
    width: 80,
    render: (r) => (r.sortOrder != null ? String(r.sortOrder) : '—'),
  },
  {
    title: '操作',
    key: 'actions',
    width: 200,
    render: (row) =>
      h(
        NSpace,
        { size: 16 },
        {
          default: () => [
            h(
              NButton,
              {
                text: true,
                type: 'primary',
                size: 'small',
                onClick: () => openEdit(row),
              },
              {
                icon: () => h(NIcon, { size: 14 }, () => h(CreateOutline)),
                default: () => '编辑',
              },
            ),
            h(
              NPopconfirm,
              {
                onPositiveClick: () => onDelete(row),
                positiveText: '删除',
                negativeText: '取消',
              },
              {
                default: () => '确定删除该产品吗？',
                trigger: () =>
                  h(
                    NButton,
                    { text: true, type: 'error', size: 'small' },
                    {
                      icon: () => h(NIcon, { size: 14 }, () => h(TrashOutline)),
                      default: () => '删除',
                    },
                  ),
              },
            ),
          ],
        },
      ),
  },
])

watch([filterCategoryPath, filterType, filterStatus], () => {
  loadProducts()
})

onMounted(async () => {
  await loadCategories()
  await loadProducts()
})
</script>

<template>
  <div class="admin-page">
    <div class="admin-page__head">
      <h1 class="admin-page__title">产品管理</h1>
      <NButton type="primary" @click="openCreate">
        <template #icon>
          <NIcon><AddOutline /></NIcon>
        </template>
        新增
      </NButton>
    </div>

    <NCard size="small" class="admin-page__card product-manage__card" :bordered="true">
      <div class="product-manage__filters">
        <NCascader
          v-model:value="filterCategoryPath"
          class="product-manage__filter-cascader"
          :options="cascaderOptions"
          placeholder="分类"
          clearable
          filterable
          size="small"
          expand-trigger="hover"
          check-strategy="all"
          :show-path="true"
        />
        <NSelect
          v-model:value="filterType"
          class="product-manage__filter-select"
          placeholder="类型"
          clearable
          size="small"
          :options="[
            { label: '标准交付', value: 'STANDARD_DELIVERY' },
            { label: '项目案例', value: 'PROJECT_CASE' },
          ]"
        />
        <NSelect
          v-model:value="filterStatus"
          class="product-manage__filter-select"
          placeholder="状态"
          clearable
          size="small"
          :options="[
            { label: '可用', value: 'AVAILABLE' },
            { label: '维护中', value: 'MAINTENANCE' },
          ]"
        />
      </div>

      <NSpin :show="loading">
        <NDataTable
          :columns="columns"
          :data="rows"
          :bordered="false"
          :single-line="false"
          size="medium"
          :row-key="(row: ProductItem) => row.id"
          :pagination="pagination"
        />
      </NSpin>
    </NCard>

    <NModal
      v-model:show="showModal"
      preset="card"
      :title="modalTitle"
      style="width: min(480px, 92vw)"
      :mask-closable="false"
    >
      <NForm label-placement="left" label-width="80">
        <NFormItem label="分类" required>
          <NCascader
            v-model:value="formCategoryPath"
            :options="cascaderOptions"
            placeholder="请选择分类"
            filterable
            expand-trigger="hover"
            check-strategy="all"
            :show-path="true"
            style="width: 100%"
          />
        </NFormItem>
        <NFormItem label="名称" required>
          <NInput v-model:value="formName" placeholder="产品名称" maxlength="255" show-count />
        </NFormItem>
        <NFormItem label="类型" required>
          <NSelect
            v-model:value="formProductType"
            style="width: 100%"
            :options="PRODUCT_TYPE_OPTIONS"
          />
        </NFormItem>
        <NFormItem label="状态" required>
          <NSelect
            v-model:value="formStatus"
            style="width: 100%"
            :options="PRODUCT_STATUS_OPTIONS"
          />
        </NFormItem>
        <NFormItem label="链接">
          <NInput v-model:value="formUrl" placeholder="https://…" maxlength="1024" />
        </NFormItem>
        <NFormItem label="登录信息">
          <NInput v-model:value="formLoginInfo" placeholder="可选" maxlength="255" />
        </NFormItem>
        <NFormItem label="描述">
          <NInput
            v-model:value="formDescription"
            type="textarea"
            placeholder="可选"
            :autosize="{ minRows: 2, maxRows: 5 }"
            maxlength="255"
            show-count
          />
        </NFormItem>
        <NFormItem label="封面图">
          <div class="product-manage__cover">
            <NImage
              v-if="displayCover"
              :src="displayCover"
              width="120"
              object-fit="cover"
              class="product-manage__cover-preview"
              preview-disabled
            />
            <div class="product-manage__cover-upload">
              <NUpload
                :key="uploadResetKey"
                :max="1"
                list-type="image-card"
                :accept="COVER_UPLOAD_ACCEPT"
                :custom-request="coverCustomRequest"
              />
              <NButton
                v-if="displayCover"
                size="tiny"
                quaternary
                @click="clearCover"
              >
                清除封面
              </NButton>
            </div>
          </div>
        </NFormItem>
        <NFormItem label="排序">
          <NInputNumber v-model:value="formSortOrder" placeholder="数字越小越靠前" :min="0" clearable style="width: 100%" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showModal = false">
            <template #icon>
              <NIcon><CloseOutline /></NIcon>
            </template>
            取消
          </NButton>
          <NButton type="primary" :loading="saving" @click="submitForm">
            <template #icon>
              <NIcon><CheckmarkOutline /></NIcon>
            </template>
            确定
          </NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
.product-manage__card {
  display: block;
}

.product-manage__filters {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  width: 100%;
  overflow-x: auto;
}

.product-manage__filter-cascader {
  width: 240px;
  min-width: 200px;
  flex: 0 0 auto;
}

.product-manage__filter-select {
  width: 118px;
  flex: 0 0 auto;
}

.product-manage__cover {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
}

.product-manage__cover-preview {
  border-radius: 8px;
  overflow: hidden;
  flex: 0 0 auto;
}

.product-manage__cover-upload {
  flex: 1 1 200px;
  min-width: 0;
}
</style>
