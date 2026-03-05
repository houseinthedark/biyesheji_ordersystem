<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-header">
        <span class="title">协议管理</span>
        <span style="color: #909399; font-size: 13px">对应用户端「个人资料」- 协议与说明</span>
      </div>

      <el-table :data="agreements" v-loading="loading">
        <el-table-column prop="title" label="协议名称" width="200" />
        <el-table-column label="标识" width="180">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.key }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后更新" width="180">
          <template #default="{ row }">{{ formatDate(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="内容预览" min-width="300">
          <template #default="{ row }">
            <div style="max-height: 40px; overflow: hidden; color: #909399; font-size: 12px" v-html="row.content?.slice(0, 100)"></div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" :title="`编辑 ${editForm.title}`" width="900px" top="3vh">
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="内容">
          <div style="border: 1px solid #dcdfe6; border-radius: 4px; width: 100%">
            <Toolbar
              :editor="editorRef"
              :defaultConfig="toolbarConfig"
              style="border-bottom: 1px solid #dcdfe6"
            />
            <Editor
              v-model="editForm.content"
              :defaultConfig="editorConfig"
              style="height: 400px; overflow-y: hidden"
              @onCreated="handleEditorCreated"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, shallowRef, onBeforeUnmount, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { getAgreements, updateAgreement, type Agreement } from '@/api/content'
import { formatDate } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const agreements = ref<Agreement[]>([])
const editVisible = ref(false)
const editorRef = shallowRef()

const editForm = reactive({
  id: '',
  title: '',
  content: '',
})

const toolbarConfig = {}
const editorConfig = { placeholder: '请输入协议内容...' }

function handleEditorCreated(editor: any) {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  editorRef.value?.destroy()
})

async function loadData() {
  loading.value = true
  try {
    agreements.value = await getAgreements()
  } finally {
    loading.value = false
  }
}

function openEdit(row: Agreement) {
  editForm.id = row.id
  editForm.title = row.title
  editForm.content = row.content || ''
  editVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await updateAgreement(editForm.id, {
      title: editForm.title,
      content: editForm.content,
    })
    ElMessage.success('保存成功')
    editVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>
