<template>
  <div class="category" v-show="showType == 0">
    <router-link class="hot" to="/hot" target="_blank">
      <div class="iconfont icon-hot"></div>
      <div class="info">热门</div>
    </router-link>
    <div
      class="category-list"
      :style="{
        'grid-template-columns': `repeat(${rowCategoryCount}, 1fr)`,
      }"
    >
      <template v-for="index in showItemCount" :key="index">
        <!-- 行数大于等于分类数-->
        <el-popover
          v-if="hasChildren(index - 1)"
          :width="187"
          trigger="hover"
          :show-arrow="false"
          :offset="5"
          :placement="index <= rowCategoryCount ? 'top' : 'bottom'"
        >
          <template #reference>
            <router-link
              :class="[
                'category-item',
                isActiveCategory(index - 1) ? 'active' : '',
              ]"
              :to="getCategoryPath(index - 1)"
            >
              {{ getCategoryName(index - 1) }}
            </router-link>
          </template>
          <div class="child-list">
            <router-link
              class="child"
              v-for="sub in categoryStore.categoryList[index - 1].children"
              :key="sub.categoryCode"
              :title="sub.categoryName"
              :to="getSubCategoryPath(index - 1, sub.categoryCode)"
            >
              {{ sub.categoryName }}
            </router-link>
          </div>
        </el-popover>
        <router-link
          v-else
          :class="[
            'category-item',
            isActiveCategory(index - 1) ? 'active' : '',
          ]"
          :to="getCategoryPath(index - 1)"
          :key="categoryStore.categoryList[index - 1].categoryCode"
        >
          {{ getCategoryName(index - 1) }}
        </router-link>
      </template>
      <!--行数 小于分类数，余数量展示更多-->
      <template
        v-if="categoryStore.categoryList.length > rowCategoryCount * 2"
      >
        <el-popover
          :width="187"
          trigger="hover"
          :show-arrow="false"
          :offset="5"
          placement="bottom-end"
        >
          <template #reference>
            <div class="category-item btn-category-more">
              更多
              <span class="iconfont icon-more"></span>
            </div>
          </template>
          <div class="child-list">
            <router-link
              class="child"
              v-for="item in moreCategories"
              :key="item.categoryCode"
              :to="`/v/${item.categoryCode}`"
              target="_blank"
            >
              {{ item.categoryName }}
            </router-link>
          </div>
        </el-popover>
      </template>
    </div>
  </div>
  <!--滚动固定在顶部-->
  <div
    :class="['category', mouseOver ? '' : 'category-out']"
    v-show="showType == 1"
  >
    <router-link class="hot hot-out" to="/hot" target="_blank">
      <div class="iconfont icon-hot"></div>
      <div class="info">热门</div>
    </router-link>
    <div
      class="category-list"
      :style="{
        'grid-template-columns': `repeat(${rowCategoryCount}, 1fr)`,
      }"
    >
      <router-link
        class="category-item"
        v-for="item in categoryStore.categoryList"
        :key="item.categoryCode"
        :to="`/v/${item.categoryCode}`"
      >
        {{ item.categoryName }}
      </router-link>
    </div>
    <div
      :class="['category-op iconfont', mouseOver ? 'icon-up' : 'icon-down']"
      v-show="categoryStore.categoryList.length > rowCategoryCount"
    ></div>
  </div>
</template>

<script setup>
import { useCategoryStore } from "@/stores/categoryStore.js";
const categoryStore = useCategoryStore();

import {
  ref,
  reactive,
  getCurrentInstance,
  nextTick,
  computed,
  provide,
  inject,
} from "vue";
import { useRoute, useRouter } from "vue-router";
const { proxy } = getCurrentInstance();
const router = useRouter();
const route = useRoute();

const props = defineProps({
  showType: {
    type: Number,
    default: 0,
  },
  mouseOver: {
    type: Boolean,
    default: false,
  },
});

// 将 proxy.rowCategoryCount 转换为响应式数据，避免在模板中直接访问 proxy
const rowCategoryCount = computed(() => proxy?.rowCategoryCount || 6);

const showItemCount = computed(() => {
  //总数量大于 行数*2 就去行数-1，增加更多按钮
  const totalCount = categoryStore.categoryList.length;
  if (totalCount > rowCategoryCount.value * 2) {
    return rowCategoryCount.value * 2 - 1;
  }
  return totalCount;
});

const moreCategories = computed(() => {
  return categoryStore.categoryList.slice(
    rowCategoryCount.value * 2 - 1,
    categoryStore.categoryList.length
  );
});

// 辅助方法 - 检查是否有子分类
const hasChildren = (index) => {
  const category = categoryStore.categoryList[index];
  return category && category.children && category.children.length > 0;
};

// 辅助方法 - 获取分类名称
const getCategoryName = (index) => {
  return categoryStore.categoryList[index]?.categoryName || '';
};

// 辅助方法 - 获取分类路径
const getCategoryPath = (index) => {
  return `/v/${categoryStore.categoryList[index]?.categoryCode || ''}`;
};

// 辅助方法 - 获取子分类路径
const getSubCategoryPath = (parentIndex, subCategoryCode) => {
  const parentCode = categoryStore.categoryList[parentIndex]?.categoryCode || '';
  return `/v/${parentCode}/${subCategoryCode}`;
};

// 辅助方法 - 检查是否为当前激活的分类
const isActiveCategory = (index) => {
  return categoryStore.categoryList[index]?.categoryCode === route.params.pCategoryCode;
};

const extendClass = computed(() => {
  if (props.showType == 0) {
    return "";
  }
  return props.mouseOver ? "" : "category-list-out";
});
</script>

<style lang="scss" scoped>
.category {
  display: flex;
  align-items: flex-start;
  .hot {
    text-align: center;
    margin-right: 40px;
    text-decoration: none;
    color: var(--text);
    .icon-hot {
      width: 46px;
      height: 46px;
      background: #f07775;
      color: #fff;
      font-size: 20px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .info {
      margin-top: 8px;
    }
  }
  .category-list {
    width: 100%;
    display: grid;
    grid-gap: 8px;
    .category-item {
      line-height: 30px;
      padding: 0px 5px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      letter-spacing: 2px;
      border: 1px solid #f1f2f3;
      border-radius: 6px;
      background-color: #f6f7f8;
      color: #61666d;
      text-align: center;
      font-weight: 400;
      text-decoration: none;
      transition: all 0.2s ease;
      &:hover {
        background: #e1e3e5;
        color: #333; // 加深字体颜色
      }
    }
    .active {
      color: var(--blue);
      font-weight: 600;
    }
    .btn-category-more {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 4px;
      .iconfont {
        font-size: 12px;
      }
    }
  }
  .category-op {
    float: right;
    margin-left: 5px;
    margin-top: 7px;
    cursor: pointer;
  }
  //鼠标移除只展示一行
  .hot-out {
    width: 80px;
    height: 30px;
    display: flex;
    align-items: center;
    .icon-hot {
      width: 30px;
      font-size: 25px;
      height: auto;
      background: none;
      color: #61666d;
    }
    .info {
      margin-top: 0px;
      font-size: 15px;
      color: #61666d;
    }
  }
}

.category-out {
  overflow: hidden;
  height: 32px;
  transition: height 0.3s ease;
}

.child-list {
  display: flex;
  flex-wrap: wrap;
  max-height: 300px;
  overflow-y: auto;
  .child {
    text-decoration: none;
    color: #61666d;
    padding: 5px;
    width: 80px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    border-radius: 3px;
    transition: all 0.2s ease;
    &:hover {
      background: #e5e5e5;
      color: #333; // 加深字体颜色
    }
  }
}
</style>