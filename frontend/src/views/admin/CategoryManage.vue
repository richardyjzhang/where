<script setup lang="ts">
import { computed, h, onMounted, ref } from 'vue'
import {
  NButton,
  NCard,
  NDataTable,
  NEmpty,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NModal,
  NPopconfirm,
  NSpace,
  NSpin,
  useMessage,
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import type { AxiosError } from 'axios'
import IconPicker from '@/components/IconPicker.vue'
import {
  createCategoryApi,
  deleteCategoryApi,
  listCategoryTreeApi,
  reorderCategoriesApi,
  updateCategoryApi,
  type CategoryTreeItem,
} from '@/api/categories'
import { renderCategoryIcon } from '@/utils/iconRenderer'
import {
  AddOutline,
  ArrowDownOutline,
  ArrowUpOutline,
  CheckmarkOutline,
  CloseOutline,
  CreateOutline,
  TrashOutline,
} from '@vicons/ionicons5'

const message = useMessage()

const loading = ref(false)
const rows = ref<CategoryTreeItem[]>([])

const showModal = ref(false)
/** null = 新增顶级；数字 = 在该父级下新增子分类 */
const createParentId = ref<number | null>(null)
const editingId = ref<number | null>(null)
const formName = ref('')
/** ionicons5 Outline 组件名，或 null */
const formIcon = ref<string | null>(null)
const saving = ref(false)

const modalTitle = computed(() => {
  if (editingId.value != null) return '编辑分类'
  if (createParentId.value != null) return '新增子分类'
  return '新增顶级分类'
})

async function load() {
  loading.value = true
  try {
    rows.value = await listCategoryTreeApi()
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    loading.value = false
  }
}

function openCreateRoot() {
  editingId.value = null
  createParentId.value = null
  formName.value = ''
  formIcon.value = null
  showModal.value = true
}

function openCreateChild(parent: CategoryTreeItem) {
  editingId.value = null
  createParentId.value = parent.id
  formName.value = ''
  formIcon.value = null
  showModal.value = true
}

function openEditRoot(row: CategoryTreeItem) {
  editingId.value = row.id
  createParentId.value = null
  formName.value = row.name ?? ''
  formIcon.value = row.icon ?? null
  showModal.value = true
}

function openEditChild(_parent: CategoryTreeItem, row: CategoryTreeItem) {
  editingId.value = row.id
  createParentId.value = null
  formName.value = row.name ?? ''
  formIcon.value = row.icon ?? null
  showModal.value = true
}

async function submitForm() {
  const n = formName.value.trim()
  if (!n) {
    message.warning('请输入名称')
    return
  }
  saving.value = true
  try {
    const icon = formIcon.value
    if (editingId.value != null) {
      await updateCategoryApi(editingId.value, { name: n, icon })
      message.success('已保存')
    } else if (createParentId.value != null) {
      await createCategoryApi({ name: n, parentId: createParentId.value, icon })
      message.success('已创建')
    } else {
      await createCategoryApi({ name: n, icon })
      message.success('已创建')
    }
    showModal.value = false
    await load()
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    saving.value = false
  }
}

async function onDelete(row: CategoryTreeItem) {
  try {
    await deleteCategoryApi(row.id)
    message.success('已删除')
    await load()
  } catch (e) {
    message.error(extractErr(e))
  }
}

async function moveItem(list: CategoryTreeItem[], index: number, direction: -1 | 1) {
  const target = index + direction
  if (target < 0 || target >= list.length) return
  const temp = list[index]
  list[index] = list[target]
  list[target] = temp
  const reorderPayload = list.map((item, i) => ({ id: item.id, sortOrder: i }))
  try {
    await reorderCategoriesApi(reorderPayload)
  } catch (e) {
    message.error(extractErr(e))
    await load()
  }
}

function moveRootUp(index: number) {
  moveItem(rows.value, index, -1)
}

function moveRootDown(index: number) {
  moveItem(rows.value, index, 1)
}

function moveChildUp(parent: CategoryTreeItem, index: number) {
  moveItem(parent.children, index, -1)
}

function moveChildDown(parent: CategoryTreeItem, index: number) {
  moveItem(parent.children, index, 1)
}

function renderIconCell(r: CategoryTreeItem) {
  const inner = renderCategoryIcon(r.icon) ?? '—'
  return h('span', { class: 'category-manage__icon-cell' }, [inner])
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

function makeChildColumns(parent: CategoryTreeItem): DataTableColumns<CategoryTreeItem> {
  return [
    {
      title: '名称',
      key: 'name',
      width: 200,
      ellipsis: { tooltip: true },
      render: (r) => r.name ?? '—',
    },
    {
      title: '图标',
      key: 'icon',
      width: 80,
      align: 'center',
      render: (r) => renderIconCell(r),
    },
    {
      title: '操作',
      key: 'actions',
      width: 320,
      render: (row) => {
        const idx = parent.children.indexOf(row)
        const isFirst = idx === 0
        const isLast = idx === parent.children.length - 1
        return h(
          NSpace,
          { size: 12 },
          {
            default: () => [
              h(
                NButton,
                {
                  text: true,
                  size: 'small',
                  disabled: isFirst,
                  onClick: () => moveChildUp(parent, idx),
                },
                {
                  icon: () => h(NIcon, { size: 14 }, () => h(ArrowUpOutline)),
                  default: () => '上移',
                },
              ),
              h(
                NButton,
                {
                  text: true,
                  size: 'small',
                  disabled: isLast,
                  onClick: () => moveChildDown(parent, idx),
                },
                {
                  icon: () => h(NIcon, { size: 14 }, () => h(ArrowDownOutline)),
                  default: () => '下移',
                },
              ),
              h(
                NButton,
                {
                  text: true,
                  type: 'primary',
                  size: 'small',
                  onClick: () => openEditChild(parent, row),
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
                  default: () => '确定删除该子分类吗？',
                  trigger: () =>
                    h(
                      NButton,
                      {
                        text: true,
                        type: 'error',
                        size: 'small',
                      },
                      {
                        icon: () => h(NIcon, { size: 14 }, () => h(TrashOutline)),
                        default: () => '删除',
                      },
                    ),
                },
              ),
            ],
          },
        )
      },
    },
  ]
}

const columns = computed<DataTableColumns<CategoryTreeItem>>(() => [
  {
    type: 'expand',
    expandable: (row) => row.parentId == null,
    renderExpand: (row) => {
      if (!row.children?.length) {
        return h(
          'div',
          { class: 'category-manage__expand-empty' },
          h(NEmpty, { size: 'small', description: '暂无子分类' }),
        )
      }
      return h(
        'div',
        { class: 'category-manage__expand-nested' },
        h(NDataTable, {
          class: 'category-manage__table',
          columns: makeChildColumns(row),
          data: row.children,
          bordered: false,
          singleLine: false,
          size: 'medium',
          rowKey: (r: CategoryTreeItem) => r.id,
        }),
      )
    },
  },
  {
    title: '名称',
    key: 'name',
    width: 200,
    ellipsis: { tooltip: true },
    render: (r) => r.name ?? '—',
  },
  {
    title: '图标',
    key: 'icon',
    width: 80,
    align: 'center',
    render: (r) => renderIconCell(r),
  },
  {
    title: '操作',
    key: 'actions',
    width: 360,
    render: (row) => {
      const idx = rows.value.indexOf(row)
      const isFirst = idx === 0
      const isLast = idx === rows.value.length - 1
      return h(
        NSpace,
        { size: 12 },
        {
          default: () => [
            h(
              NButton,
              {
                text: true,
                size: 'small',
                disabled: isFirst,
                onClick: () => moveRootUp(idx),
              },
              {
                icon: () => h(NIcon, { size: 14 }, () => h(ArrowUpOutline)),
                default: () => '上移',
              },
            ),
            h(
              NButton,
              {
                text: true,
                size: 'small',
                disabled: isLast,
                onClick: () => moveRootDown(idx),
              },
              {
                icon: () => h(NIcon, { size: 14 }, () => h(ArrowDownOutline)),
                default: () => '下移',
              },
            ),
            h(
              NButton,
              {
                text: true,
                type: 'primary',
                size: 'small',
                onClick: () => openCreateChild(row),
              },
              {
                icon: () => h(NIcon, { size: 14 }, () => h(AddOutline)),
                default: () => '子分类',
              },
            ),
            h(
              NButton,
              {
                text: true,
                type: 'primary',
                size: 'small',
                onClick: () => openEditRoot(row),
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
                default: () =>
                  row.children?.length
                    ? '该分类下仍有子分类，删除将一并删除子分类（子分类下不能有产品）。确定删除吗？'
                    : '确定删除该分类吗？',
                trigger: () =>
                  h(
                    NButton,
                    {
                      text: true,
                      type: 'error',
                      size: 'small',
                    },
                    {
                      icon: () => h(NIcon, { size: 14 }, () => h(TrashOutline)),
                      default: () => '删除',
                    },
                  ),
              },
            ),
          ],
        },
      )
    },
  },
])

onMounted(() => {
  load()
})
</script>

<template>
  <div class="admin-page">
    <div class="admin-page__head">
      <h1 class="admin-page__title">分类管理</h1>
      <NButton type="primary" @click="openCreateRoot">
        <template #icon>
          <NIcon><AddOutline /></NIcon>
        </template>
        新增顶级分类
      </NButton>
    </div>

    <NCard size="small" class="admin-page__card" :bordered="true">
      <NSpin :show="loading">
        <!-- 数据里用 children 存二级分类，但展示靠 expand 内嵌表格；必须改掉默认 childrenKey，
             否则 Naive 会把 children 再渲染成树形表格行，与展开区重复，看起来像三级且子行带「子分类」 -->
        <NDataTable
          class="category-manage__table"
          :columns="columns"
          :data="rows"
          :bordered="false"
          :single-line="false"
          size="medium"
          :row-key="(row: CategoryTreeItem) => row.id"
          :pagination="false"
          children-key="__naive_tree_disabled__"
        />
      </NSpin>
    </NCard>

    <NModal
      v-model:show="showModal"
      preset="card"
      :title="modalTitle"
      style="width: min(520px, 94vw)"
      :mask-closable="false"
    >
      <NForm label-placement="left" label-width="72">
        <NFormItem label="名称" required>
          <NInput v-model:value="formName" placeholder="分类名称" maxlength="255" show-count />
        </NFormItem>
        <NFormItem label="图标">
          <IconPicker v-model="formIcon" />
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
.category-manage__expand-empty {
  padding: 12px 12px 12px 72px;
}

.category-manage__expand-nested {
  padding: 4px 12px 12px 72px;
}

.category-manage__table :deep(.n-data-table-td) {
  vertical-align: middle;
}

.category-manage__icon-cell {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  min-height: 1.25em;
}

.category-manage__icon-cell :deep(.n-icon) {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
