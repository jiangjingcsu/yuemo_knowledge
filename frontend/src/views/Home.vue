<template>
  <div class="home-container">
    <a-layout class="layout">
      <a-layout-header class="header">
        <div class="header-left">
          <div class="logo">
            <span class="logo-icon">💡</span>
            <span class="logo-text">知识管理</span>
          </div>
        </div>
        <div class="header-center">
          <div class="breadcrumb">
            <template v-for="(item, index) in breadcrumbPath" :key="index">
              <span 
                :class="['breadcrumb-item', { active: index === breadcrumbPath.length - 1 }]"
                @click="handleBreadcrumbClick(item.id, index)"
                :style="{ cursor: index < breadcrumbPath.length - 1 ? 'pointer' : 'default' }"
              >
                {{ item.name }}
              </span>
              <span v-if="index < breadcrumbPath.length - 1" class="breadcrumb-separator">/</span>
            </template>
          </div>
        </div>
        <div class="header-right">
          <a-button type="text" class="header-btn">
            <template #icon><ShareAltOutlined /></template>
            分享
          </a-button>
          <a-button type="text" class="header-btn" @click="handleAddRootNode">
            <template #icon><PlusOutlined /></template>
            新增大纲
          </a-button>
          <a-button type="primary" class="header-btn" @click="aiModalVisible = true">
            <template #icon><RobotOutlined /></template>
            AI 对话
          </a-button>
          <a-divider type="vertical" />
          <a-dropdown>
            <div class="user-avatar">
              <a-avatar size="small">{{ userStore.userInfo.username?.charAt(0) || 'U' }}</a-avatar>
              <span class="username">{{ userStore.userInfo.username }}</span>
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item key="change-password" @click="handleChangePassword">修改密码</a-menu-item>
                <a-menu-item key="clear-cache" @click="handleClearCache">清除缓存</a-menu-item>
                <a-menu-divider />
                <a-menu-item key="logout" @click="handleLogout">退出登录</a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      
      <a-layout class="main-layout">
        <a-layout-sider 
          class="outline-sider" 
          :width="280"
          :collapsed-width="0"
          :collapsible="true"
          :collapsed="siderCollapsed"
          @collapse="siderCollapsed = $event"
        >
          <div class="sider-toolbar">
            <a-input-search
              v-model:value="searchKeyword"
              placeholder="搜索节点名称..."
              @search="handleSearch"
              @input="handleSearchInput"
              @clear="handleSearchClear"
              allow-clear
            />
          </div>
          <div class="outline-tree-wrapper">
            <a-tree
              v-if="treeData.length > 0"
              :tree-data="outlineTreeData"
              :selected-keys="selectedKeys"
              :expanded-keys="expandedKeys"
              @select="handleNodeSelect"
              @expand="handleExpand"
              :auto-expand-parent="false"
              :show-icon="false"
            >
              <template #title="{ data }">
                <div class="tree-node-title">
                  <span class="node-name" @click.stop="toggleExpand(data.key)">{{ data.title }}</span>
                  <div class="node-actions" @click.stop>
                    <a-button type="text" size="small" @click.stop="handleAddChild(data)">
                      <template #icon><PlusOutlined /></template>
                    </a-button>
                    <a-button type="text" size="small" @click.stop="handleEditNode(data)">
                      <template #icon><EditOutlined /></template>
                    </a-button>
                    <a-popconfirm
                      title="确定删除此节点吗？"
                      ok-text="删除"
                      cancel-text="取消"
                      @confirm.stop="handleDeleteNode(data)"
                    >
                      <a-button type="text" size="small" danger>
                        <template #icon><DeleteOutlined /></template>
                      </a-button>
                    </a-popconfirm>
                  </div>
                </div>
              </template>
            </a-tree>
            <div v-else class="empty-tree">
              <a-empty description="暂无大纲" />
            </div>
          </div>
        </a-layout-sider>
        
        <a-layout-content class="content">
          <div v-if="currentNode" class="detail-panel">
            <div class="detail-header">
              <div class="detail-title">
                <h1>{{ currentNode.name }}</h1>
                <a-tag :color="getLevelColor(currentNode.level)">
                  {{ getLevelText(currentNode.level) }}
                </a-tag>
              </div>
              <div class="detail-actions">
                <a-button @click="handleEditCurrentNode">
                  <template #icon><EditOutlined /></template>
                  编辑
                </a-button>
                <a-button @click="handleAddChildNode">
                  <template #icon><PlusOutlined /></template>
                  添加子节点
                </a-button>
              </div>
            </div>
            
            <a-divider />
            
            <div class="detail-content">
              <div class="content-section">
                <div class="section-header">
                  <span class="section-title">节点说明</span>
                  <div class="section-actions">
                    <a-button type="link" @click="handleEditContent">
                      <template #icon><EditOutlined /></template>
                      编辑
                    </a-button>
                    <a-popconfirm
                      title="确定删除此节点的说明内容吗？"
                      ok-text="删除"
                      cancel-text="取消"
                      @confirm="handleDeleteContent"
                    >
                      <a-button type="link" danger>
                        <template #icon><DeleteOutlined /></template>
                        删除说明
                      </a-button>
                    </a-popconfirm>
                  </div>
                </div>
                <div class="section-body">
                  <div v-if="nodeContent" class="content-text" v-html="formatContent(nodeContent)" @click="handleImageClick"></div>
                  <a-empty v-else description="暂无说明内容，点击上方编辑按钮添加">
                    <a-button type="primary" @click="handleEditContent">添加说明</a-button>
                  </a-empty>
                </div>
              </div>
            </div>
          </div>
          
          <div v-else class="no-selection">
            <div class="no-selection-content">
              <FileTextOutlined class="no-selection-icon" />
              <div class="no-selection-text">选择一个节点查看详情</div>
              <div class="no-selection-hint">从左侧大纲选择一个节点，或双击编辑节点</div>
            </div>
          </div>
        </a-layout-content>
      </a-layout>
    </a-layout>
    
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      @ok="handleModalOk"
      :confirm-loading="modalLoading"
      width="520px"
    >
      <a-form :model="nodeForm" layout="vertical">
        <a-form-item label="节点名称" required>
          <a-input
            v-model:value="nodeForm.name"
            placeholder="请输入节点名称"
            :maxlength="30"
            show-count
          />
        </a-form-item>
        <a-form-item v-if="modalType === 'add'" label="父节点">
          <a-tree-select
            v-model:value="nodeForm.parentId"
            :tree-data="outlineTreeData"
            placeholder="选择父节点（留空为根节点）"
            allow-clear
            :dropdown-match-select-width="false"
            tree-default-expand-all
          />
        </a-form-item>
      </a-form>
    </a-modal>
    
    <a-modal
      v-model:open="contentModalVisible"
      :title="`📝 编辑说明 - ${currentNode?.name}`"
      width="800px"
      :footer="null"
    >
      <div class="content-editor">
        <div class="editor-toolbar">
          <a-space>
            <a-tooltip title="上传图片到光标位置（最大 20MB）">
              <a-button @click="triggerFileInput" :loading="uploadingImage">
                <template #icon><PictureOutlined /></template>
                上传图片
              </a-button>
            </a-tooltip>
            <a-tooltip title="上传视频到光标位置（最大 500MB）">
              <a-button @click="triggerVideoInput" :loading="uploadingVideo">
                <template #icon><VideoCameraOutlined /></template>
                上传视频
              </a-button>
            </a-tooltip>
            <a-tooltip title="将光标移动到要插入的位置，然后点击上传">
              <span style="color: #999; font-size: 12px;">
                💡 提示：先将光标移到要插入的位置
              </span>
            </a-tooltip>
          </a-space>
        </div>
        <a-textarea
          v-model:value="editContent"
          placeholder="请输入节点说明内容，支持 Markdown 语法..."
          :rows="20"
          style="resize: vertical;"
        />
        <input
          ref="fileInputRef"
          type="file"
          accept="image/*"
          style="display: none"
          @change="handleUploadImage"
        />
        <input
          ref="videoInputRef"
          type="file"
          accept="video/*"
          style="display: none"
          @change="handleUploadVideo"
        />
        <div class="editor-footer">
          <span class="char-count">{{ editContent.length }} 字符</span>
          <a-space>
            <a-button @click="contentModalVisible = false">取消</a-button>
            <a-button type="primary" @click="handleSaveContent" :loading="savingContent">保存</a-button>
          </a-space>
        </div>
      </div>
    </a-modal>
    
    <!-- 图片预览模态框 -->
    <a-modal
      v-model:open="imagePreviewVisible"
      title="图片预览"
      width="90vw"
      height="90vh"
      :footer="null"
      @cancel="handleCloseImagePreview"
    >
      <div class="image-preview-container">
        <div 
          class="image-preview-area"
          @mousedown="handleMouseDown"
          @mousemove="handleMouseMove"
          @mouseup="handleMouseUp"
          @mouseleave="handleMouseUp"
        >
          <img 
            :src="previewImage" 
            class="preview-image"
            :style="{
              transform: `scale(${previewImageScale}) translate(${translateX}px, ${translateY}px)`,
              transition: isDragging ? 'none' : 'transform 0.2s ease'
            }"
            alt="预览图片"
          />
        </div>
        <div class="image-preview-controls">
          <a-button @click="handleZoomIn">
            <template #icon><PlusOutlined /></template>
            放大
          </a-button>
          <a-button @click="handleZoomOut">
            <template #icon><DeleteOutlined /></template>
            缩小
          </a-button>
          <a-button @click="handleReset">
            <template #icon><ReloadOutlined /></template>
            重置
          </a-button>
          <a-button type="primary" @click="handleCloseImagePreview">
            关闭
          </a-button>
        </div>
      </div>
    </a-modal>
    
    <!-- AI 对话模态框 -->
    <a-modal
      v-model:open="aiModalVisible"
      title="🤖 AI 知识助手"
      width="800px"
      :footer="null"
      @cancel="handleCloseAIModal"
    >
      <div class="ai-dialog-container">
        <div class="ai-messages" ref="aiMessagesRef">
          <div v-for="(message, index) in aiMessages" :key="index" :class="['ai-message', message.role]">
            <div class="message-avatar">{{ message.role === 'user' ? '👤' : '🤖' }}</div>
            <div class="message-content">{{ message.content }}</div>
          </div>
          <div v-if="aiLoading" class="ai-message bot">
            <div class="message-avatar">🤖</div>
            <div class="message-content">
              <a-spin tip="AI 思考中..." size="small" />
            </div>
          </div>
        </div>
        <div class="ai-input-area">
          <a-input
            v-model:value="aiInput"
            placeholder="请输入您的问题..."
            :disabled="aiLoading"
            @keyup.enter="handleAISubmit"
          >
            <template #append>
              <a-button type="primary" @click="handleAISubmit" :loading="aiLoading">
                发送
              </a-button>
            </template>
          </a-input>
          <div class="ai-hints">
            <span class="hint-text">💡 提示：AI 会基于知识库内容回答问题</span>
          </div>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import MarkdownIt from 'markdown-it'
import {
  PlusOutlined,
  FileTextOutlined,
  EditOutlined,
  DeleteOutlined,
  ShareAltOutlined,
  PictureOutlined,
  VideoCameraOutlined,
  ReloadOutlined,
  RobotOutlined
} from '@ant-design/icons-vue'
import { nodeApi, aiApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// Markdown 解析器
const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true
})

// 为所有链接添加 target="_blank" 属性
md.renderer.rules.link_open = function(tokens, idx, options, env, self) {
  const token = tokens[idx]
  const targetIndex = token.attrIndex('target')
  if (targetIndex < 0) {
    token.attrPush(['target', '_blank'])
  }
  return self.renderToken(tokens, idx, options)
}

const treeData = ref([])
const selectedKeys = ref([])
const expandedKeys = ref([])
const currentNode = ref(null)
const nodeContent = ref('')
const siderCollapsed = ref(false)
const searchKeyword = ref('')
let searchDebounceTimer = null

// AI 对话相关状态
const aiModalVisible = ref(false)
const aiInput = ref('')
const aiLoading = ref(false)
const aiMessages = ref([])
const aiMessagesRef = ref(null)

// 计算当前节点的完整路径
const breadcrumbPath = computed(() => {
  if (!currentNode.value) {
    return [
      { name: '知识库', id: null },
      { name: 'Java 知识体系', id: treeData.value[0]?.id || null }
    ]
  }
  
  const path = [{ name: '知识库', id: null }]
  let node = currentNode.value
  const nodePath = []
  
  // 从当前节点向上查找，构建路径
  while (node) {
    nodePath.unshift({ name: node.name, id: node.id })
    // 查找父节点
    node = findParentNode(treeData.value, node.parentId)
  }
  
  return [...path, ...nodePath]
})

// 查找父节点
const findParentNode = (nodes, parentId) => {
  if (!parentId) return null
  
  for (const node of nodes) {
    if (node.id === parentId) {
      return node
    }
    if (node.children) {
      const found = findParentNode(node.children, parentId)
      if (found) {
        return found
      }
    }
  }
  return null
}

const modalVisible = ref(false)
const modalTitle = ref('')
const modalType = ref('add')
const modalLoading = ref(false)
const nodeForm = ref({
  name: '',
  parentId: null
})

const contentModalVisible = ref(false)
const editContent = ref('')
const savingContent = ref(false)
const uploadingImage = ref(false)
const uploadingVideo = ref(false)
const fileInputRef = ref(null)
const videoInputRef = ref(null)

// 图片预览相关
const imagePreviewVisible = ref(false)
const previewImage = ref('')
const previewImageScale = ref(1)
const isDragging = ref(false)
const startX = ref(0)
const startY = ref(0)
const translateX = ref(0)
const translateY = ref(0)

const outlineTreeData = computed(() => {
  const convert = (data) => {
    return data.map(item => ({
      key: item.id,
      value: item.id,
      id: item.id,
      title: item.name,
      level: item.level,
      isLeaf: !item.hasChildren,
      children: item.children && item.children.length > 0 
        ? convert(item.children) 
        : item.hasChildren ? [] : undefined
    }))
  }
  return convert(treeData.value)
})

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const handleChangePassword = () => {
  router.push('/change-password')
}

const handleClearCache = async () => {
  try {
    await nodeApi.clearCache()
    message.success('缓存清除成功')
    // 重新加载知识树
    await loadTree()
  } catch (error) {
    message.error('清除缓存失败：' + (error.message || '请稍后重试'))
  }
}

// 处理面包屑点击事件
const handleBreadcrumbClick = async (nodeId, index) => {
  // 跳过第一个 "知识库" 项
  if (index === 0) return
  
  if (nodeId) {
    // 加载节点详情
    await loadNodeDetail(nodeId)
    
    // 展开到该节点的所有父节点
    const nodePath = breadcrumbPath.value.slice(1, index + 1)
    const expandKeys = nodePath
      .filter(item => item.id)
      .map(item => item.id)
    
    // 更新展开的节点
    expandedKeys.value = expandKeys
    
    // 选择当前节点
    selectedKeys.value = [nodeId]
  } else if (index === 1 && treeData.value.length > 0) {
    // 点击 "Java 知识体系" 时，选择第一个根节点
    const firstNode = treeData.value[0]
    await loadNodeDetail(firstNode.id)
    selectedKeys.value = [firstNode.id]
    expandedKeys.value = []
  }
}

const loadTree = async () => {
  try {
    const res = await nodeApi.getNodes(null)
    treeData.value = res.data || []
    
    if (treeData.value.length > 0 && selectedKeys.value.length === 0) {
      const firstNode = treeData.value[0]
      selectedKeys.value = [firstNode.id]
      // 不设置 expandedKeys，让节点默认是收缩状态
      await loadNodeDetail(firstNode.id)
    }
  } catch (error) {
    console.error('加载知识树失败:', error)
    if (error.response?.status === 401) {
      // 401 错误会被 request.js 的拦截器处理，自动跳转到登录页
      return
    }
    message.error('加载知识树失败：' + (error.message || '请稍后重试'))
  }
}

const loadNodeDetail = async (nodeId) => {
  try {
    const node = findNodeById(treeData.value, nodeId)
    if (node) {
      currentNode.value = node
      await loadNodeContent(nodeId)
    }
  } catch (error) {
    message.error('加载节点详情失败')
  }
}

const loadNodeContent = async (nodeId) => {
  try {
    const res = await nodeApi.getContent(nodeId)
    nodeContent.value = res.data || ''
  } catch (error) {
    console.error(error)
    nodeContent.value = ''
  }
}

const findNodeById = (data, id) => {
  for (const item of data) {
    if (item.id === id) return item
    if (item.children) {
      const found = findNodeById(item.children, id)
      if (found) return found
    }
  }
  return null
}

const handleNodeSelect = async (keys, { node }) => {
  if (keys.length > 0) {
    selectedKeys.value = keys
    await loadNodeDetail(keys[0])
  }
}

const handleExpand = async (keys) => {
  expandedKeys.value = keys
  // 处理新展开的节点，加载其子节点
  if (keys.length > 0) {
    const lastKey = keys[keys.length - 1]
    await loadChildren(lastKey)
  }
}

const loadChildren = async (parentId) => {
  try {
    // 先检查是否已经加载过子节点
    const parentNode = findNodeById(treeData.value, parentId)
    if (parentNode && parentNode.children && parentNode.children.length > 0) {
      // 已经加载过子节点，直接返回
      return parentNode.children
    }
    
    // 从服务器加载子节点
    const res = await nodeApi.getNodes(parentId)
    const children = res.data || []
    
    // 将子节点添加到树数据中
    if (parentNode) {
      // 保持子节点的原始结构，包含 hasChildren 字段
      parentNode.children = children.map(item => ({
        id: item.id,
        name: item.name,
        parentId: item.parentId,
        level: item.level,
        sortOrder: item.sortOrder,
        hasChildren: item.hasChildren,
        children: item.hasChildren ? [] : undefined
      }))
    }
    
    return children
  } catch (error) {
    console.error('加载子节点失败:', error)
    return []
  }
}

const toggleExpand = async (key) => {
  if (expandedKeys.value.includes(key)) {
    // 如果已经展开，移除当前节点 key 和所有子节点 key 来收缩
    const keysToRemove = getAllChildKeys(key)
    keysToRemove.push(key)  // 添加当前节点本身
    expandedKeys.value = expandedKeys.value.filter(k => !keysToRemove.includes(k))
  } else {
    expandedKeys.value = [...expandedKeys.value, key]
    // 展开时加载子节点
    await loadChildren(key)
  }
  // 同时触发节点选择，加载节点详情
  selectedKeys.value = [key]
  await loadNodeDetail(key)
}

const getAllChildKeys = (parentId) => {
  const keys = []
  const findChildren = (data, parentId) => {
    data.forEach(item => {
      if (item.id === parentId && item.children) {
        item.children.forEach(child => {
          keys.push(child.id)
          if (child.children) {
            findChildren(child.children, child.id)
          }
        })
      } else if (item.children) {
        findChildren(item.children, parentId)
      }
    })
  }
  findChildren(treeData.value, parentId)
  return keys
}

const handleAddRootNode = () => {
  modalType.value = 'add'
  modalTitle.value = '新增大纲'
  nodeForm.value = { name: '', parentId: null }
  modalVisible.value = true
}

const handleAddChild = (data) => {
  modalType.value = 'add'
  modalTitle.value = '添加子节点'
  nodeForm.value = { name: '', parentId: data.id }
  modalVisible.value = true
}

const handleAddChildNode = () => {
  if (!currentNode.value) {
    message.warning('请先选择一个节点')
    return
  }
  modalType.value = 'add'
  modalTitle.value = '添加子节点'
  nodeForm.value = { name: '', parentId: currentNode.value.id }
  modalVisible.value = true
}

const handleEditNode = (data) => {
  modalType.value = 'edit'
  modalTitle.value = '编辑节点'
  const nodeName = data.name || data.title || ''
  nodeForm.value = { name: nodeName, parentId: null, editId: data.id }
  modalVisible.value = true
}

const handleEditCurrentNode = () => {
  if (!currentNode.value) {
    message.error('请先选择一个节点')
    return
  }
  handleEditNode({ id: currentNode.value.id, name: currentNode.value.name })
}

const handleDeleteNode = async (data) => {
  if (!data || !data.id) {
    message.error('节点 ID 无效')
    return
  }
  
  try {
    await nodeApi.deleteNode(data.id)
    message.success('删除成功')
    
    // 从本地 treeData 中移除节点，而不是重新加载整个树
    removeNodeFromTree(treeData.value, data.id)
    
    if (currentNode.value && currentNode.value.id === data.id) {
      currentNode.value = null
      selectedKeys.value = []
    }
  } catch (error) {
    message.error('删除失败：' + (error.message || '未知错误'))
  }
}

// 递归从树中移除节点
const removeNodeFromTree = (nodes, nodeId) => {
  for (let i = 0; i < nodes.length; i++) {
    if (nodes[i].id === nodeId) {
      nodes.splice(i, 1)
      return true
    }
    if (nodes[i].children) {
      if (removeNodeFromTree(nodes[i].children, nodeId)) {
        return true
      }
    }
  }
  return false
}

const handleModalOk = async () => {
  if (!nodeForm.value.name.trim()) {
    message.warning('请输入节点名称')
    return
  }
  
  modalLoading.value = true
  try {
    if (modalType.value === 'edit') {
      await nodeApi.updateNode(nodeForm.value.editId, { name: nodeForm.value.name })
      message.success('更新成功')
      
      // 直接更新本地 treeData 中的节点
      updateNodeInTree(treeData.value, nodeForm.value.editId, { name: nodeForm.value.name })
      
      // 如果当前节点是被编辑的节点，更新 currentNode
      if (currentNode.value && currentNode.value.id === nodeForm.value.editId) {
        currentNode.value.name = nodeForm.value.name
      }
    } else {
      const res = await nodeApi.addNode({
        name: nodeForm.value.name,
        parentId: nodeForm.value.parentId
      })
      message.success('添加成功')
      
      // 获取新创建的节点信息
      const newNode = res.data
      
      // 添加到本地 treeData 中
      if (nodeForm.value.parentId) {
        // 添加到指定父节点
        addNodeToParent(treeData.value, nodeForm.value.parentId, newNode)
        
        // 展开父节点，让新节点可见
        if (!expandedKeys.value.includes(nodeForm.value.parentId)) {
          expandedKeys.value = [...expandedKeys.value, nodeForm.value.parentId]
        }
      } else {
        // 添加为根节点
        treeData.value.push(newNode)
      }
      
      // 选中新创建的节点
      selectedKeys.value = [newNode.id]
      currentNode.value = newNode
    }
    modalVisible.value = false
  } catch (error) {
    console.error(error)
    message.error('操作失败')
  } finally {
    modalLoading.value = false
  }
}

// 递归更新树中的节点
const updateNodeInTree = (nodes, nodeId, updates) => {
  for (const node of nodes) {
    if (node.id === nodeId) {
      Object.assign(node, updates)
      return true
    }
    if (node.children) {
      if (updateNodeInTree(node.children, nodeId, updates)) {
        return true
      }
    }
  }
  return false
}

// 添加节点到指定父节点
const addNodeToParent = (nodes, parentId, newNode) => {
  for (const node of nodes) {
    if (node.id === parentId) {
      if (!node.children) {
        node.children = []
      }
      node.children.push(newNode)
      node.hasChildren = true
      return true
    }
    if (node.children) {
      if (addNodeToParent(node.children, parentId, newNode)) {
        return true
      }
    }
  }
  return false
}

const handleEditContent = () => {
  if (!currentNode.value) return
  editContent.value = nodeContent.value
  contentModalVisible.value = true
}

const handleSaveContent = async () => {
  if (!currentNode.value) return
  
  savingContent.value = true
  try {
    await nodeApi.saveContent(currentNode.value.id, editContent.value)
    message.success('保存成功')
    nodeContent.value = editContent.value
    contentModalVisible.value = false
  } catch (error) {
    message.error('保存失败')
  } finally {
    savingContent.value = false
  }
}

const handleDeleteContent = async () => {
  if (!currentNode.value) return
  
  try {
    await nodeApi.deleteContent(currentNode.value.id)
    message.success('删除说明成功')
    nodeContent.value = ''
  } catch (error) {
    message.error('删除说明失败：' + (error.message || '未知错误'))
  }
}

const handleUploadImage = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    message.error('只支持 JPG、PNG、GIF、WebP 格式的图片')
    return
  }
  
  // 验证文件大小（20MB）
  if (file.size > 20 * 1024 * 1024) {
    message.error('图片大小不能超过 20MB')
    return
  }
  
  uploadingImage.value = true
  
  try {
    const res = await nodeApi.uploadImage(file)
    const imageUrl = res.data
    
    // 获取当前光标位置
    const textarea = document.querySelector('.content-editor textarea')
    const startPos = textarea?.selectionStart || 0
    const endPos = textarea?.selectionEnd || 0
    
    // 生成 Markdown 图片格式
    const markdownImage = `![${file.name}](${imageUrl})\n`
    
    // 在光标位置插入图片
    const beforeText = editContent.value.slice(0, startPos)
    const afterText = editContent.value.slice(endPos)
    editContent.value = beforeText + markdownImage + afterText
    
    message.success('图片上传成功')
    
    // 等待 DOM 更新后恢复光标位置
    await nextTick()
    if (textarea) {
      const newPos = startPos + markdownImage.length
      textarea.setSelectionRange(newPos, newPos)
      textarea.focus()
    }
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '未知错误'
    message.error('图片上传失败：' + errorMsg)
  } finally {
    uploadingImage.value = false
    // 清空 file input
    if (fileInputRef.value) {
      fileInputRef.value.value = ''
    }
  }
}

const triggerFileInput = () => {
  fileInputRef.value?.click()
}

const triggerVideoInput = () => {
  videoInputRef.value?.click()
}

const handleUploadVideo = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 验证文件类型
  const allowedTypes = ['video/mp4', 'video/webm', 'video/ogg']
  if (!allowedTypes.includes(file.type)) {
    message.error('只支持 MP4、WebM、OGG 格式的视频文件')
    return
  }
  
  // 验证文件大小（500MB）
  if (file.size > 500 * 1024 * 1024) {
    message.error('视频大小不能超过 500MB')
    return
  }
  
  uploadingVideo.value = true
  
  try {
    const res = await nodeApi.uploadVideo(file)
    const videoUrl = res.data
    
    // 获取当前光标位置
    const textarea = document.querySelector('.content-editor textarea')
    const startPos = textarea?.selectionStart || 0
    const endPos = textarea?.selectionEnd || 0
    
    // 生成 HTML 视频标签
    const videoHtml = `\n<video controls width="100%">\n  <source src="${videoUrl}" type="${file.type}">\n  您的浏览器不支持视频标签\n</video>\n`
    
    // 在光标位置插入视频
    const beforeText = editContent.value.slice(0, startPos)
    const afterText = editContent.value.slice(endPos)
    editContent.value = beforeText + videoHtml + afterText
    
    message.success('视频上传成功')
    
    // 等待 DOM 更新后恢复光标位置
    await nextTick()
    if (textarea) {
      const newPos = startPos + videoHtml.length
      textarea.setSelectionRange(newPos, newPos)
      textarea.focus()
    }
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '未知错误'
    message.error('视频上传失败：' + errorMsg)
  } finally {
    uploadingVideo.value = false
    // 清空 file input
    if (videoInputRef.value) {
      videoInputRef.value.value = ''
    }
  }
}

const handleSearch = (value) => {
  if (!value) return
  
  const searchResults = findAllNodesByName(treeData.value, value.trim())
  if (searchResults.length > 0) {
    // 展开所有匹配节点的父节点
    const expandKeys = []
    searchResults.forEach(node => {
      const parentPath = getNodePath(treeData.value, node.id)
      expandKeys.push(...parentPath)
    })
    
    expandedKeys.value = [...new Set(expandKeys)]
    selectedKeys.value = [searchResults[0].id]
    loadNodeDetail(searchResults[0].id)
    
    if (searchResults.length === 1) {
      message.success(`找到：${searchResults[0].name}`)
    } else {
      message.info(`找到 ${searchResults.length} 个匹配节点，已显示第一个：${searchResults[0].name}`)
    }
  } else {
    message.info('未找到匹配的节点')
  }
}

// 实时搜索输入处理（防抖）
const handleSearchInput = (value) => {
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
  }
  
  if (!value || value.trim() === '') {
    return
  }
  
  searchDebounceTimer = setTimeout(() => {
    const searchResults = findAllNodesByName(treeData.value, value.trim())
    if (searchResults.length > 0) {
      // 展开所有匹配节点的父节点
      const expandKeys = []
      searchResults.forEach(node => {
        const parentPath = getNodePath(treeData.value, node.id)
        expandKeys.push(...parentPath)
      })
      
      expandedKeys.value = [...new Set(expandKeys)]
    }
  }, 300) // 300ms 防抖
}

// 清除搜索
const handleSearchClear = () => {
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
    searchDebounceTimer = null
  }
}

// 查找所有匹配的节点
const findAllNodesByName = (data, name) => {
  const results = []
  const searchValue = name.toLowerCase()
  
  const search = (nodes) => {
    for (const item of nodes) {
      if (item.name.toLowerCase().includes(searchValue)) {
        results.push(item)
      }
      if (item.children) {
        search(item.children)
      }
    }
  }
  
  search(data)
  return results
}

// 获取节点的路径（所有父节点的ID）
const getNodePath = (data, targetId) => {
  const path = []
  
  const findPath = (nodes, currentPath = []) => {
    for (const item of nodes) {
      if (item.id === targetId) {
        return currentPath
      }
      if (item.children) {
        const result = findPath(item.children, [...currentPath, item.id])
        if (result) {
          return result
        }
      }
    }
    return null
  }
  
  return findPath(data) || []
}

const getLevelColor = (level) => {
  const colors = ['', 'blue', 'green', 'orange', 'red', 'purple']
  return colors[level] || 'blue'
}

const getLevelText = (level) => {
  const texts = ['', '一级', '二级', '三级', '四级', '五级']
  return texts[level] || `${level}级`
}

// 图片预览相关函数
const handleImageClick = (event) => {
  if (event.target.tagName === 'IMG') {
    previewImage.value = event.target.src
    previewImageScale.value = 1
    translateX.value = 0
    translateY.value = 0
    imagePreviewVisible.value = true
  }
}

const handleCloseImagePreview = () => {
  imagePreviewVisible.value = false
  previewImage.value = ''
  previewImageScale.value = 1
  translateX.value = 0
  translateY.value = 0
}

const handleZoomIn = () => {
  if (previewImageScale.value < 3) {
    previewImageScale.value += 0.2
  }
}

const handleZoomOut = () => {
  if (previewImageScale.value > 0.5) {
    previewImageScale.value -= 0.2
  }
}

const handleReset = () => {
  previewImageScale.value = 1
  translateX.value = 0
  translateY.value = 0
}

const handleMouseDown = (event) => {
  isDragging.value = true
  startX.value = event.clientX - translateX.value
  startY.value = event.clientY - translateY.value
}

const handleMouseMove = (event) => {
  if (isDragging.value) {
    translateX.value = event.clientX - startX.value
    translateY.value = event.clientY - startY.value
  }
}

const handleMouseUp = () => {
  isDragging.value = false
}

const formatContent = (content) => {
  if (!content) return ''
  // 使用 Markdown 解析器渲染内容
  return md.render(content)
}

watch(expandedKeys, (newKeys, oldKeys) => {
  if (oldKeys && oldKeys.length > newKeys.length) {
    const removedKeys = oldKeys.filter(k => !newKeys.includes(k))
    removedKeys.forEach(removedKey => {
      const allChildren = getAllChildKeys(removedKey)
      allChildren.forEach(childKey => {
        if (newKeys.includes(childKey)) {
          const index = newKeys.indexOf(childKey)
          newKeys.splice(index, 1)
        }
      })
    })
    expandedKeys.value = [...newKeys]
  }
}, { deep: true })

// AI 对话相关方法
const handleCloseAIModal = () => {
  aiModalVisible.value = false
}

const handleAISubmit = async () => {
  const question = aiInput.value.trim()
  if (!question) {
    return
  }

  aiMessages.value.push({
    role: 'user',
    content: question
  })
  aiInput.value = ''
  aiLoading.value = true

  await nextTick()
  scrollAIMessagesToBottom()

  try {
    const res = await aiApi.ask(question)
    aiMessages.value.push({
      role: 'bot',
      content: res.data
    })
  } catch (error) {
    aiMessages.value.push({
      role: 'bot',
      content: '抱歉，发生了错误：' + (error.message || '未知错误')
    })
  } finally {
    aiLoading.value = false
    await nextTick()
    scrollAIMessagesToBottom()
  }
}

const scrollAIMessagesToBottom = () => {
  if (aiMessagesRef.value) {
    aiMessagesRef.value.scrollTop = aiMessagesRef.value.scrollHeight
  }
}

onMounted(() => {
  loadTree()
})
</script>

<style scoped lang="less">
.home-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.layout {
  height: 100%;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  height: 56px;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .logo-icon {
    font-size: 24px;
  }
  
  .logo-text {
    font-size: 16px;
    font-weight: 600;
    color: #333;
  }
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  
  .breadcrumb-item {
    color: #666;
    
    &.active {
      color: #333;
      font-weight: 500;
    }
  }
  
  .breadcrumb-separator {
    color: #ccc;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-btn {
  color: #666;
  
  &:hover {
    color: #333;
  }
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  
  &:hover {
    background: #f5f5f5;
  }
  
  .username {
    font-size: 14px;
    color: #333;
  }
}

.main-layout {
  height: calc(100vh - 56px);
  overflow: hidden;
  display: flex;
  flex-direction: row;
}

.outline-sider {
  height: 100%;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  overflow: hidden;
}

.sider-toolbar {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.outline-tree-wrapper {
  height: calc(100vh - 56px - 68px);
  overflow: auto;
  padding: 8px;
  
  :deep(.ant-tree) {
    min-width: max-content;
  }
  
  :deep(.ant-tree-treenode) {
    width: max-content;
  }
  
  :deep(.ant-tree-node-content-wrapper) {
    min-width: max-content;
  }
  
  &::-webkit-scrollbar {
    width: 8px;
    height: 8px;
  }
  
  &::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 4px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 4px;
    
    &:hover {
      background: #a8a8a8;
    }
  }
}

.tree-node-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-width: 200px;
  
  .node-name {
    flex-shrink: 0;
    white-space: nowrap;
  }
  
  .node-actions {
    display: none;
    gap: 2px;
    flex-shrink: 0;
    
    .ant-btn {
      padding: 0 4px;
    }
  }
  
  &:hover .node-actions {
    display: flex;
  }
}

.empty-tree {
  padding: 40px 0;
}

.content {
  flex: 1;
  height: 100%;
  background: #f5f5f5;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.detail-panel {
  height: 100%;
  overflow: auto;
  background: #fff;
  padding: 24px;
  
  &::-webkit-scrollbar {
    width: 6px;
    height: 6px;
  }
  
  &::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
    
    &:hover {
      background: #a8a8a8;
    }
  }
}

.detail-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  
  .detail-title {
    display: flex;
    align-items: center;
    gap: 12px;
    
    h1 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
      color: #333;
    }
  }
  
  .detail-actions {
    display: flex;
    gap: 8px;
  }
}

.detail-content {
  .content-section {
    margin-bottom: 24px;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 12px;
      
      .section-title {
        font-size: 16px;
        font-weight: 500;
        color: #333;
      }
      
      .section-actions {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
    
    .section-body {
      background: #fafafa;
      border-radius: 8px;
      padding: 16px;
      
      .content-text {
        line-height: 1.8;
        color: #333;
        word-wrap: break-word;
        overflow-wrap: break-word;
        
        // Markdown 图片样式
        img {
          max-width: 100%;
          height: auto;
          border-radius: 4px;
          margin: 12px 0;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          cursor: pointer;
          transition: transform 0.2s;
          
          &:hover {
            transform: scale(1.02);
          }
        }
        
        // Markdown 链接样式
        a {
          color: #1890ff;
          text-decoration: none;
          
          &:hover {
            text-decoration: underline;
          }
        }
        
        // 视频样式
        video {
          max-width: 100%;
          border-radius: 4px;
          margin: 12px 0;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          background: #000;
        }
        
        // 代码块样式
        pre {
          background: #f6f8fa;
          padding: 12px;
          border-radius: 4px;
          overflow-x: auto;
          margin: 12px 0;
          
          code {
            background: transparent;
            padding: 0;
          }
        }
        
        // 行内代码样式
        code {
          background: #f6f8fa;
          padding: 2px 6px;
          border-radius: 3px;
          font-family: 'Consolas', 'Monaco', monospace;
          font-size: 0.9em;
        }
        
        // 引用块样式
        blockquote {
          border-left: 4px solid #1890ff;
          padding-left: 16px;
          margin: 12px 0;
          color: #666;
          background: #f9f9f9;
          padding: 8px 16px;
        }
        
        // 列表样式
        ul, ol {
          padding-left: 24px;
          margin: 12px 0;
        }
        
        // 表格样式
        table {
          border-collapse: collapse;
          width: 100%;
          margin: 12px 0;
          
          th, td {
            border: 1px solid #e8e8e8;
            padding: 8px 12px;
            text-align: left;
          }
          
          th {
            background: #fafafa;
            font-weight: 600;
          }
        }
        
        // 标题样式
        h1, h2, h3, h4, h5, h6 {
          margin: 16px 0 12px;
          font-weight: 600;
          line-height: 1.4;
          
          &:first-child {
            margin-top: 0;
          }
        }
        
        h1 {
          font-size: 24px;
          border-bottom: 2px solid #e8e8e8;
          padding-bottom: 8px;
        }
        
        h2 {
          font-size: 20px;
          border-bottom: 1px solid #e8e8e8;
          padding-bottom: 6px;
        }
        
        h3 {
          font-size: 18px;
        }
        
        h4 {
          font-size: 16px;
        }
      }
    }
  }
}

.child-nodes-list {
  .child-node-item {
    display: flex;
    align-items: center;
    padding: 12px;
    background: #fff;
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    margin-bottom: 8px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      border-color: #1890ff;
      background: #e6f7ff;
    }
    
    .child-node-name {
      flex: 1;
      font-size: 14px;
      color: #333;
    }
  }
}

.no-selection {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  
  .no-selection-content {
    text-align: center;
    
    .no-selection-icon {
      font-size: 64px;
      color: #d9d9d9;
      margin-bottom: 16px;
    }
    
    .no-selection-text {
      font-size: 18px;
      color: #333;
      margin-bottom: 8px;
    }
    
    .no-selection-hint {
      font-size: 14px;
      color: #999;
    }
  }
}

.content-editor {
  .editor-toolbar {
    margin-bottom: 12px;
    padding: 8px;
    background: #fafafa;
    border-radius: 4px;
  }
  
  .editor-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 16px;
    
    .char-count {
      font-size: 12px;
      color: #999;
    }
  }
}

// 图片预览样式
.image-preview-container {
  display: flex;
  flex-direction: column;
  height: 80vh;
  
  .image-preview-area {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f0f0f0;
    position: relative;
    overflow: auto;
    cursor: grab;
    
    &:active {
      cursor: grabbing;
    }
    
    .preview-image {
      max-width: 100%;
      max-height: 100%;
      object-fit: contain;
    }
  }
  
  .image-preview-controls {
    display: flex;
    justify-content: center;
    gap: 12px;
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #e8e8e8;
  }
}

// AI 对话样式
.ai-dialog-container {
  display: flex;
  flex-direction: column;
  height: 600px;
  
  .ai-messages {
    flex: 1;
    overflow-y: auto;
    padding: 16px;
    background: #f5f5f5;
    border-radius: 8px;
    margin-bottom: 16px;
    
    .ai-message {
      display: flex;
      gap: 12px;
      margin-bottom: 16px;
      
      &.user {
        flex-direction: row-reverse;
        
        .message-avatar {
          background: #1890ff;
        }
        
        .message-content {
          background: #1890ff;
          color: #fff;
        }
      }
      
      &.bot {
        .message-avatar {
          background: #52c41a;
        }
        
        .message-content {
          background: #fff;
          color: #333;
          border: 1px solid #e8e8e8;
        }
      }
      
      .message-avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
        flex-shrink: 0;
      }
      
      .message-content {
        max-width: 70%;
        padding: 12px 16px;
        border-radius: 8px;
        line-height: 1.6;
        word-wrap: break-word;
        white-space: pre-wrap;
      }
    }
    
    &::-webkit-scrollbar {
      width: 6px;
    }
    
    &::-webkit-scrollbar-track {
      background: #f1f1f1;
      border-radius: 3px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: #c1c1c1;
      border-radius: 3px;
      
      &:hover {
        background: #a8a8a8;
      }
    }
  }
  
  .ai-input-area {
    .ai-hints {
      margin-top: 8px;
      
      .hint-text {
        font-size: 12px;
        color: #999;
      }
    }
  }
}
</style>
