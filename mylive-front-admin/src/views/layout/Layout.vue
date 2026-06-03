<template>
  <div class="layout-body">
    <el-container>
      <el-aside class="aside">
        <div class="logo">
          <span>Mylive管理后台</span>
        </div>
        <div class="menu-panel">
          <el-menu
            :default-openeds="defaultOpeneds"
            :collapse-transition="false"
            class="el-menu-vertical-demo"
            background-color="#3d3c4a"
            text-color="#fff"
            active-text-color="#fff"
            router
            :defaultActive="route.path"
          >
            <template v-for="item in menuList">
              <el-sub-menu :index="item.path" v-if="item.children">
                <template #title>
                  <i :class="['iconfont', item.icon]"></i>
                  <span class="menu-name">{{ item.menuName }}</span>
                </template>
                <el-menu-item
                  :index="subItem.path"
                  v-for="subItem in item.children"
                >
                  <span class="menu-name">{{
                    subItem.menuName
                  }}</span></el-menu-item
                >
              </el-sub-menu>
              <el-menu-item :index="item.path" v-else>
                <i :class="['iconfont', item.icon]"></i>
                <template #title>
                  <span class="menu-name">{{ item.menuName }}</span>
                </template>
              </el-menu-item>
            </template>
          </el-menu>
        </div>
      </el-aside>
      <el-container>
        <el-header class="header"> </el-header>
        <el-main class="main-content">
          <div class="content-body">
            <router-view />
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from "vue-router";
import { ref, watch } from "vue";
const router = useRouter();
const route = useRoute();

//系统菜单
const menuList = [
  {
    menuName: "首页",
    path: "/home",
    icon: "icon-home",
  },
  {
    menuName: "内容管理",
    path: "/content",
    icon: "icon-content",
    children: [
      {
        menuName: "分类管理",
        path: "/content/category",
      },
      {
        menuName: "稿件管理",
        path: "/content/video",
      },
    ],
  },
  {
    menuName: "互动管理",
    path: "/interact",
    icon: "icon-hudong",
    children: [
      {
        menuName: "评论管理",
        path: "/interact/comment",
      },
      {
        menuName: "弹幕管理",
        path: "/interact/danmu",
      },
    ],
  },
  {
    menuName: "用户管理",
    path: "/user/userList",
    icon: "icon-fans",
  },
  {
    menuName: "系统设置",
    path: "/setting",
    icon: "icon-setting",
  },
];

//默认选中
const defaultActive = ref();
//aside宽度
//默认展开的菜单
const defaultOpeneds = ref([]);
//菜单转换为map
const init = () => {
  menuList.forEach((item) => {
    defaultOpeneds.value.push(item.path);
  });
};

init();
</script>

<style lang="scss" scoped>
.layout-body {
  .aside {
    background: #222228; // B站侧边栏深灰黑
    width: 250px;
    .logo {
      display: flex;
      height: 50px;
      color: #fff;
      background: #000000; // B站 Logo 区常用纯黑
      align-items: center;
      font-size: 18px;
      padding-left: 5px;
      font-weight: bold;
      letter-spacing: 1px;
    }
    .menu-panel {
      height: calc(100vh - 50px);
      :deep(.el-menu) {
        border-right: none;
        background-color: #222228;

        // 菜单项通用样式
        .el-menu-item,
        .el-sub-menu__title {
          color: #e0e0e6; // 非激活文字色（B站风格浅灰）
          background: transparent !important;
          height: 48px;
          line-height: 48px;
          padding: 0 20px !important;
          margin: 4px 0;

          .iconfont {
            margin-right: 12px;
            font-size: 18px;
          }

          .menu-name {
            padding-left: 0; // 原 padding-left 移除，由布局控制
          }
        }

        // 激活状态
        .el-menu-item.is-active,
        .el-sub-menu.is-active > .el-sub-menu__title {
          color: #ffffff !important;
          background: #fb7299 !important; // B站品牌粉
          border-radius: 4px;
        }

        // Hover 状态
        .el-menu-item:hover,
        .el-sub-menu__title:hover {
          color: #fb7299 !important;
          background: rgba(251, 114, 153, 0.1) !important; // 淡粉色背景
        }

        // 子菜单项（二级菜单）
        .el-menu-item {
          padding-left: 45px !important;
          &:hover {
            background: rgba(251, 114, 153, 0.1) !important;
          }
        }
      }
    }
  }

  .header {
    background: #ffffff;
    border-bottom: 1px solid #e5e5e5;
    height: 50px;
    line-height: 50px;
    padding: 0 10px !important;
    display: flex;
    align-items: center;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05); // 轻微阴影，更现代

    .op-menu {
      font-size: 20px;
      cursor: pointer;
      color: #333;
    }
  }

  .main-content {
    padding: 0;
    .content-body {
      overflow: hidden;
      padding: 15px;
      background-color: #f5f7fa; // 主内容区浅灰背景（B站管理后台常用）
    }
  }
}
</style>