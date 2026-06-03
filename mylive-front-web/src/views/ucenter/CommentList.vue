<template>
  <div class="comment-panel">
    <VideoSearchSelect @loadData="loadData4VideoSelect"></VideoSearchSelect>
    <Table
      ref="tableInfoRef"
      :columns="columns"
      :fetch="loadDataList"
      :dataSource="tableData"
      :options="tableOptions"
      :extHeight="tableOptions.extHeight"
      :loading="loading"
    >
      <template #slotComment="{ index, row }">
        <div class="comment-info">
          <Avatar :avatar="row.avatar" :userId="row.userId"></Avatar>
          <div class="comment">
            <div class="user-info">
              <router-link
                target="_blank"
                class="a-link nick-name"
                :to="`/user/${row.userId}`"
                >{{ row.nickName }}
              </router-link>
              <template v-if="row.replyUserId && row.replyNickName">
                回复@
                <router-link
                  target="_blank"
                  class="a-link nick-name"
                  :to="`/user/${row.replyUserId}`"
                  >{{ row.replyNickName }} </router-link
                >的评论
              </template>
            </div>

            <div class="content">{{ row.content }}</div>
            <div v-if="row.imgPath" class="image-show">
              <Cover
                :source="getImageThumbnailUrl(row.imgPath)"
                :preview="true"
                fit="cover"
              ></Cover>
            </div>
            <div class="time-info">
              <div class="time">{{ formatDate(row.postTime) }}</div>
              <div
                class="iconfont icon-delete"
                @click="delComment(row.commentId)"
                title="删除评论"
              ></div>
            </div>
          </div>
        </div>
      </template>

      <template #slotVideo="{ index, row }">
        <router-link
          :to="`/video/${row.videoId}`"
          target="_blank"
          class="a-link video-link"
        >
          <Cover :source="row.videoCover" :alt="row.videoName"></Cover>
          <div class="video-name">{{ row.videoName }}</div>
        </router-link>
      </template>
    </Table>
  </div>
</template>

<script setup>
import VideoSearchSelect from "./VideoSerchSelect.vue";
import Table from "@/components/Table.vue";
import { ref, reactive, getCurrentInstance, nextTick, computed } from "vue";
import { useRouter, useRoute } from "vue-router";
const { proxy } = getCurrentInstance();
const router = useRouter();
const route = useRoute();

const currentVideoId = ref(route.query.videoId);
const loading = ref(false);

const loadData4VideoSelect = (videoId) => {
  currentVideoId.value = videoId;
  loadDataList();
};

// 获取图片缩略图 URL
const getImageThumbnailUrl = (imgPath) => {
  return `${imgPath}${proxy?.imageThumbnailSuffix || ''}`;
};

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  // 如果已经是格式化好的字符串，直接返回
  if (typeof dateString === 'string' && dateString.includes('-')) {
    return dateString;
  }
  // 否则尝试解析为日期
  const date = new Date(dateString);
  if (isNaN(date.getTime())) return dateString;
  
  const now = new Date();
  const diffInHours = (now - date) / (1000 * 60 * 60);
  
  if (diffInHours < 24) {
    return `${Math.floor(diffInHours)}小时前`;
  } else if (diffInHours < 24 * 7) {
    return `${Math.floor(diffInHours / 24)}天前`;
  } else {
    return date.toLocaleDateString('zh-CN');
  }
};

const columns = [
  {
    label: "评论信息",
    scopedSlots: "slotComment",
    minWidth: 300,
  },
  {
    label: "视频信息",
    scopedSlots: "slotVideo",
    width: 150,
  },
];

const tableInfoRef = ref();
const tableOptions = ref({
  extHeight: 10,
});

const tableData = ref({
  pageNo: 1,
  pageSize: 10,
  total: 0,
  list: [],
});

const loadDataList = async () => {
  if (loading.value) return;
  
  loading.value = true;
  try {
    let params = {
      pageNo: tableData.value.pageNo,
      pageSize: tableData.value.pageSize,
      videoId: currentVideoId.value,
    };
    
    // 如果没有视频ID，不请求数据
    if (!currentVideoId.value) {
      tableData.value = {
        pageNo: 1,
        pageSize: 10,
        total: 0,
        list: [],
      };
      return;
    }
    
    let result = await proxy.Request({
      url: proxy.Api.ucLoadComment,
      params: params,
    });
    
    if (result && result.data) {
      Object.assign(tableData.value, result.data);
    } else {
      // 请求失败时重置数据
      tableData.value.list = [];
      tableData.value.total = 0;
    }
  } catch (error) {
    console.error('加载评论列表失败:', error);
    proxy.Message.error('加载评论列表失败，请稍后重试');
    tableData.value.list = [];
    tableData.value.total = 0;
  } finally {
    loading.value = false;
  }
};

const delComment = (commentId) => {
  if (!commentId) {
    proxy.Message.warning('评论ID无效');
    return;
  }
  
  proxy.Confirm({
    message: "确定要删除这条评论吗？",
    okfun: async () => {
      try {
        let result = await proxy.Request({
          url: proxy.Api.ucDelComment,
          params: {
            commentId,
          },
        });
        if (result) {
          proxy.Message.success("删除成功");
          loadDataList();
        } else {
          proxy.Message.error("删除失败，请稍后重试");
        }
      } catch (error) {
        console.error('删除评论失败:', error);
        proxy.Message.error('删除失败，请稍后重试');
      }
    },
  });
};

// 初始化加载
nextTick(() => {
  if (currentVideoId.value) {
    loadDataList();
  }
});
</script>

<style lang="scss" scoped>
.comment-panel {
  .comment-info {
    display: flex;
    align-items: flex-start;
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .comment {
      margin-left: 10px;
      flex: 1;
      
      .user-info {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 4px;
        margin-bottom: 8px;
        
        .nick-name {
          font-weight: 600;
          color: var(--text);
        }
      }
      
      .content {
        color: var(--text3);
        line-height: 1.5;
        margin-bottom: 8px;
        word-break: break-word;
      }
    }
    
    .time-info {
      display: flex;
      align-items: center;
      font-size: 12px;
      color: #999;
      
      .time {
        margin-right: 8px;
      }
      
      .iconfont {
        margin-left: 5px;
        font-size: 13px;
        cursor: pointer;
        color: #ff4d4f;
        transition: color 0.2s ease;
        
        &:hover {
          color: #d9363e;
        }
      }
    }
  }
  
  .video-link {
    display: block;
    text-decoration: none;
    
    .video-name {
      text-decoration: none;
      color: var(--text3);
      font-size: 13px;
      margin-top: 5px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      transition: color 0.2s ease;
      
      &:hover {
        color: var(--blue);
      }
    }
  }
}

.image-show {
  width: 100px;
  height: 100px;
  overflow: hidden;
  margin: 5px 0px;
  border-radius: 4px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}
</style>