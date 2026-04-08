<script setup lang="ts">
import { computed, h, onMounted, ref } from 'vue'
import {
  NButton,
  NCard,
  NDataTable,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NModal,
  NPopconfirm,
  NSpace,
  NSpin,
  NSwitch,
  NTag,
  useMessage,
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import type { AxiosError } from 'axios'
import {
  createUserApi,
  deleteUserApi,
  listUsersApi,
  updateUserApi,
  type UserItem,
} from '@/api/users'
import { useAuthStore } from '@/stores/auth'
import {
  AddOutline,
  CheckmarkOutline,
  CloseOutline,
  CreateOutline,
  TrashOutline,
} from '@vicons/ionicons5'

const message = useMessage()
const auth = useAuthStore()

const loading = ref(false)
const rows = ref<UserItem[]>([])

const showModal = ref(false)
const editing = ref<UserItem | null>(null)
const formUsername = ref('')
const formNickname = ref('')
const formAdmin = ref(false)
const saving = ref(false)

const modalTitle = computed(() => (editing.value ? '编辑用户' : '新增用户'))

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

function formatTime(iso: string | null) {
  if (!iso) return '—'
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  return d.toLocaleString()
}

async function load() {
  loading.value = true
  try {
    rows.value = await listUsersApi()
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  formUsername.value = ''
  formNickname.value = ''
  formAdmin.value = false
  showModal.value = true
}

function openEdit(row: UserItem) {
  editing.value = row
  formUsername.value = row.username
  formNickname.value = row.nickname ?? ''
  formAdmin.value = row.admin
  showModal.value = true
}

async function submitForm() {
  const u = formUsername.value.trim()
  if (!u) {
    message.warning('请输入登录名')
    return
  }
  saving.value = true
  try {
    const body = {
      username: u,
      nickname: formNickname.value.trim() || null,
      admin: formAdmin.value,
    }
    if (editing.value) {
      await updateUserApi(editing.value.id, body)
      message.success('已保存')
    } else {
      await createUserApi(body)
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

async function onDelete(row: UserItem) {
  try {
    await deleteUserApi(row.id)
    message.success('已删除')
    await load()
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

const columns = computed<DataTableColumns<UserItem>>(() => [
  { title: '登录名', key: 'username', ellipsis: { tooltip: true } },
  { title: '昵称', key: 'nickname', ellipsis: { tooltip: true }, render: (r) => r.nickname ?? '—' },
  {
    title: '角色',
    key: 'admin',
    width: 100,
    render: (r) =>
      h(
        NTag,
        { type: r.admin ? 'success' : 'default', size: 'medium', round: true },
        { default: () => (r.admin ? '管理员' : '普通') },
      ),
  },
  {
    title: '创建时间',
    key: 'createdAt',
    width: 180,
    render: (r) => formatTime(r.createdAt),
  },
  {
    title: '操作',
    key: 'actions',
    width: 200,
    render: (row) => {
      const isSelf = auth.username != null && row.username === auth.username
      return h(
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
                default: () => '确定删除该用户吗？',
                trigger: () =>
                  h(
                    NButton,
                    {
                      text: true,
                      type: 'error',
                      size: 'small',
                      disabled: isSelf,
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
      <h1 class="admin-page__title">用户管理</h1>
      <NButton type="primary" @click="openCreate">
        <template #icon>
          <NIcon><AddOutline /></NIcon>
        </template>
        新增
      </NButton>
    </div>

    <NCard size="small" class="admin-page__card" :bordered="true">
      <NSpin :show="loading">
        <NDataTable
          :columns="columns"
          :data="rows"
          :bordered="false"
          :single-line="false"
          size="medium"
          :row-key="(row: UserItem) => row.id"
          :pagination="pagination"
        />
      </NSpin>
    </NCard>

    <NModal
      v-model:show="showModal"
      preset="card"
      :title="modalTitle"
      style="width: min(420px, 92vw)"
      :mask-closable="false"
    >
      <NForm label-placement="left" label-width="72">
        <NFormItem label="登录名" required>
          <NInput v-model:value="formUsername" placeholder="唯一，用于登录标识" maxlength="64" show-count />
        </NFormItem>
        <NFormItem label="昵称">
          <NInput v-model:value="formNickname" placeholder="可选" maxlength="128" show-count />
        </NFormItem>
        <NFormItem label="管理员">
          <NSwitch v-model:value="formAdmin" />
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
