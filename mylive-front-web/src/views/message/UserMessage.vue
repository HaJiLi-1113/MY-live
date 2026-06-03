<template>
  <div class="message-panel">
    <div class="left-panel">
      <div class="message-title">消息中心</div>
      <div 
        :class="[
          'message-part',
          route.params.messageType == item.messageTypeCode ? 'active' : '',
        ]" 
        v-for="item in messageNav" 
        :key="item.messageTypeCode"
        @click="selectMessageType(item)"
      >
        <div :class="['iconfont', item.icon]">{{ item.name }}</div>
        <div class="message-count" v-if="item.noReadCount > 0">
          {{ formatMessageCount(item.noReadCount) }}
        </div>
      </div>
    </div>
    <div class="right-panel">
      <div class="home" v-if="!route.params.messageType">
        <div class="iconfont icon-message"></div>
      </div>
      <div class="message-list" v-else>
        <DataList 
          :dataSource="dataSource" 
          @loadData="loadDataList"
          :loading="loading"
        >
          <template #default="{ data }">
            <MessageSys 
              :data="data" 
              v-if="data.messageType == 1" 
              @delMessage="delMessage"
            ></MessageSys>
            <MessageItem 
              :data="data" 
              v-else 
              @delMessage="delMessage"
            ></MessageItem>
          </template>
          <template #empty>
            <div class="empty-state">
              <div class="iconfont icon-message-empty"></div>
              <div class="empty-text">暂无消息</div>
            </div>
          </template>
        </DataList>
      </div>
    </div>
  </div>
</template>

<script setup>
import MessageSys from './MessageSys.vue'
import MessageItem from './MessageItem.vue'
import { ref, reactive, getCurrentInstance, nextTick, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
const { proxy } = getCurrentInstance()
const router = useRouter()
const route = useRoute()

import { useLoginStore } from '@/stores/loginStore.js'
const loginStore = useLoginStore()

const messageNav = ref([
  {
    name: '系统通知',
    messageTypeCode: 'sys',
    messageType: 1,
    noReadCount: 0,
    icon: 'icon-sys-message',
  },
  {
    name: '收到的赞',
    messageTypeCode: 'like',
    messageType: 2,
    noReadCount: 0,
    icon: 'icon-good',
  },
  {
    name: '收到收藏',
    messageTypeCode: 'collection',
    messageType: 3,
    noReadCount: 0,
    icon: 'icon-collection',
  },
  {
    name: '评论和@',
    messageTypeCode: 'comment',
    messageType: 4,
    noReadCount: 0,
    icon: 'icon-comment',
  },
])

const curMessageNav = ref({})
const loading = ref(false)
const initialLoadComplete = ref(false)

// 格式化消息数量显示
const formatMessageCount = (count) => {
  return count > 99 ? "99+" : count
}

const selectMessageType = async (item) => {
  // 避免重复点击同一类型
  if (route.params.messageType === item.messageTypeCode) {
    return
  }
  
  await readAll(item)
  
  //设置总的消息数
  loginStore.readMessageCount(item.noReadCount)

  curMessageNav.value = item
  router.push(`/message/${item.messageTypeCode}`)
  await loadDataList()
}

const dataSource = ref({
  pageNo: 1,
  pageSize: 10,
  total: 0,
  list: [],
})

const loadDataList = async () => {
  if (loading.value || !curMessageNav.value.messageType) {
    return
  }
  
  loading.value = true
  try {
    let params = {
      pageNo: dataSource.value.pageNo || 1,
      messageType: curMessageNav.value.messageType,
    }
    
    let result = await proxy.Request({
      url: proxy.Api.loadUserMessage,
      params,
    })
    
    if (result && result.data) {
      dataSource.value = result.data
    } else {
      // 请求失败时重置数据
      dataSource.value = {
        pageNo: 1,
        pageSize: 10,
        total: 0,
        list: [],
      }
    }
  } catch (error) {
    console.error('加载消息列表失败:', error)
    proxy.Message.error('加载消息失败，请稍后重试')
    dataSource.value = {
      pageNo: 1,
      pageSize: 10,
      total: 0,
      list: [],
    }
  } finally {
    loading.value = false
    initialLoadComplete.value = true
  }
}

const delMessage = (messageId) => {
  if (!messageId) {
    proxy.Message.warning('消息ID无效')
    return
  }
  
  proxy.Confirm({
    message: '确定要删除这条消息吗？',
    okfun: async () => {
      try {
        let result = await proxy.Request({
          url: proxy.Api.delMessage,
          params: {
            messageId,
          },
        })
        if (result) {
          proxy.Message.success("删除成功")
          await loadDataList()
          // 重新获取未读消息计数
          await getNoReadCountGroup()
        } else {
          proxy.Message.error("删除失败，请稍后重试")
        }
      } catch (error) {
        console.error('删除消息失败:', error)
        proxy.Message.error('删除失败，请稍后重试')
      }
    },
  })
}

const getNoReadCountGroup = async () => {
  try {
    let result = await proxy.Request({
      url: proxy.Api.getNoReadCountGroup,
    })
    if (result && result.data) {
      messageNav.value.forEach((nav) => {
        const messageTypeData = result.data.find((item) => {
          return item.messageType == nav.messageType
        })
        if (messageTypeData) {
          nav.noReadCount = messageTypeData.messageCount || 0
        } else {
          nav.noReadCount = 0
        }
      })
    }
  } catch (error) {
    console.error('获取未读消息计数失败:', error)
    // 失败时不更新计数，保持现有值
  }
}

// 初始化获取未读消息计数
getNoReadCountGroup()

const readAll = async (item) => {
  if (item.noReadCount <= 0) {
    return
  }
  
  try {
    let result = await proxy.Request({
      url: proxy.Api.readAll,
      params: {
        messageType: item.messageType,
      },
    })
    if (result) {
      item.noReadCount = 0
    }
  } catch (error) {
    console.error('标记消息为已读失败:', error)
    // 失败时不更新计数，下次重新获取
  }
}

// 监听路由变化
watch(() => route.params.messageType, (newType, oldType) => {
  if (newType) {
    const foundNav = messageNav.value.find((item) => {
      return item.messageTypeCode == newType
    })
    if (foundNav) {
      curMessageNav.value = foundNav
      // 只有在初始加载完成后才自动加载数据，避免与 onMounted 冲突
      if (initialLoadComplete.value) {
        loadDataList()
      }
    }
  }
}, { immediate: true })

onMounted(() => {
  if (route.params.messageType) {
    const foundNav = messageNav.value.find((item) => {
      return item.messageTypeCode == route.params.messageType
    })
    if (foundNav) {
      curMessageNav.value = foundNav
      loadDataList()
    }
  }
})
</script>

<style lang="scss" scoped>
.message-panel {
  display: flex;
  height: calc(100vh - 180px);
  width: 1200px;
  margin: 0px auto;
  .left-panel {
    background-image: url(../../assets/creation_bg.png);
    background-repeat: no-repeat;
    background-size: 100% auto;
    background-color: #fff;
    width: 200px;
    border-radius: 5px;
    padding: 20px 10px;
    border: 1px solid #ddd;
    margin: 10px 0px;
    .message-title {
      font-size: 20px;
      line-height: 45px;
      padding-left: 10px;
      font-weight: 600;
      color: #262626;
    }
    .message-part {
      cursor: pointer;
      line-height: 50px;
      border-radius: 5px;
      padding: 0px 10px;
      align-items: center;
      display: flex;
      align-items: center;
      font-size: 14px;
      transition: all 0.2s ease;
      &:hover {
        background: #f8f8f8;
      }

      .iconfont {
        &::before {
          margin-right: 5px;
          transition: transform 0.2s ease;
        }
      }

      .message-count {
        background: #f56c6c;
        color: #fff;
        padding: 0px 4px;
        height: 20px;
        min-width: 20px;
        line-height: 20px;
        display: inline-block;
        border-radius: 5px;
        text-align: center;
        margin-left: 5px;
        font-size: 12px;
        animation: pulse 2s infinite;
      }
    }

    .active {
      color: var(--blue);
      background: #f8f8f8;
      font-weight: 600;
    }
  }
  .right-panel {
    flex: 1;
    margin-left: 10px;
    background: #fff;
    border-radius: 5px;
    border: 1px solid #ddd;
    margin: 10px 0px;
    margin-left: 10px;
    .home {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      .iconfont {
        font-size: 200px;
        color: #ececec;
        transition: transform 0.3s ease;
        &:hover {
          transform: scale(1.05);
        }
      }
    }
    .message-list {
      height: 100%;
      padding: 10px;
      overflow: auto;
    }
    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100%;
      color: #999;
      .iconfont {
        font-size: 80px;
        margin-bottom: 16px;
        opacity: 0.5;
      }
      .empty-text {
        font-size: 16px;
      }
    }
  }
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4);
  }
  70% {
    box-shadow: 0 0 0 8px rgba(245, 108, 108, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0);
  }
}
</style>