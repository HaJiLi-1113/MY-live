<template>
  <div class="my-video-list-title" v-if="seriesList.length > 0">
    <router-link class="title" :to="`/user/${route.params.userId}/series`"
      >我的视频列表</router-link
    >
    <span
      class="iconfont icon-add op-btn new-btn"
      @click="showVideoSeries"
      v-if="myself"
      >新建</span
    >
  </div>
  <div class="part-item" v-for="item in seriesList" :key="item.seriesId">
    <div class="part-title">
      <div class="title-panel">
        <router-link
          class="title"
          :to="`/user/${route.params.userId}/series/${item.seriesId}`"
          >{{ item.seriesName }}
        </router-link>
        <div class="count-info">{{ item.videoInfoList.length }}</div>
      </div>
      <router-link
        class="op-btn"
        :to="`/user/${route.params.userId}/series/${item.seriesId}`"
        >更多&gt;</router-link
      >
    </div>
    <div class="video-list5">
      <VideoItem :data="video" v-for="video in item.videoInfoList" :key="video.videoId"> </VideoItem>
    </div>
  </div>
  <VideoSeriesEdit
    ref="videoSeriesEditRef"
    @reload="loadSeriesList"
  ></VideoSeriesEdit>
</template>

<script setup>
import "@/assets/scss/uhome.scss";
import VideoSeriesEdit from "./VideoSeriesEdit.vue";
import VideoItem from "./VideoItem.vue";
import { ref, getCurrentInstance, computed } from "vue";
const { proxy } = getCurrentInstance();
import { useRoute } from "vue-router";
const route = useRoute();
import { useLoginStore } from "@/stores/loginStore.js";
const loginStore = useLoginStore();

//是否是自己
const myself = computed(() => {
  return loginStore.userInfo?.userId == route.params.userId;
});

//视频系列
const seriesList = ref([]);
const loadSeriesList = async () => {
  let result = await proxy.Request({
    url: proxy.Api.uHomeSeriesLoadVideoSeriesWithVideo,
    params: {
      userId: route.params.userId,
    },
  });
  if (!result) {
    return;
  }
  seriesList.value = result.data;
};
loadSeriesList();

const videoSeriesEditRef = ref();
const showVideoSeries = () => {
  videoSeriesEditRef.value.show();
};
</script>

<style lang="scss" scoped>
.my-video-list-title {
  margin-top: 15px;
  .title {
    text-decoration: none;
    color: var(--text);
    font-size: 16px;
  }
  .new-btn {
    margin-left: 10px;
    padding: 5px 10px;
    cursor: pointer;
  }
}

.part-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  
  .title-panel {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .title {
      font-size: 15px;
      text-decoration: none;
      color: var(--text);
    }
    
    .count-info {
      background: var(--bg-secondary);
      border-radius: 10px;
      padding: 2px 8px;
      font-size: 12px;
      color: var(--text-secondary);
    }
  }
  
  .op-btn {
    font-size: 12px;
    color: var(--primary);
    text-decoration: none;
  }
}
</style>