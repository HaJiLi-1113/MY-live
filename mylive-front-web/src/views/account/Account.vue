<template>
  <div>
    <Dialog
      :show="loginStore.showLogin"
      :buttons="dialogConfig.buttons"
      width="1000px"
      :showCancel="false"
      @close="closeDialog"
      :padding="0"
      :draggable="false"
      :top="100"
    >
      <div class="dialog-panel">
        <!-- 左侧角色区域 -->
        <div class="bg">
          <img :src="proxy.Utils.getLocalImage('1.GIF')" />
        </div>
        
        <!-- 右侧表单区域 -->
        <el-form
          class="login-register"
          :model="formData"
          :rules="rules"
          ref="formDataRef"
        >
          <!-- 登录/注册切换 -->
          <div class="tab-panel">
            <div 
              :class="[opType == 0 ? 'active' : '']" 
              @click="showPanel(1)"
            >
              登录
            </div>
            <div 
              :class="[opType == 1 ? 'active' : '']" 
              @click="showPanel(0)"
            >
              注册
            </div>
          </div>
          
          <!-- 输入框 -->
          <el-form-item prop="email">
            <el-input
              size="large"
              clearable
              placeholder="请输入邮箱"
              v-model="formData.email"
              maxLength="150"
            >
              <template #prefix>
                <span class="iconfont icon-account"></span>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password" v-if="opType == 1">
            <el-input
              show-password
              size="large"
              placeholder="请输入密码"
              v-model="formData.password"
            >
              <template #prefix>
                <span class="iconfont icon-password"></span>
              </template>
            </el-input>
          </el-form-item>
          
          <div v-if="opType == 0">
            <el-form-item prop="nickName">
              <el-input
                size="large"
                clearable
                placeholder="请输入昵称"
                v-model="formData.nickName"
                maxLength="20"
              >
                <template #prefix>
                  <span class="iconfont icon-account"></span>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="registerPassword">
              <el-input
                show-password
                type="password"
                size="large"
                placeholder="请输入密码"
                v-model="formData.registerPassword"
              >
                <template #prefix>
                  <span class="iconfont icon-password"></span>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="reRegisterPassword">
              <el-input
                show-password
                type="password"
                size="large"
                placeholder="请再次输入密码"
                v-model="formData.reRegisterPassword"
              >
                <template #prefix>
                  <span class="iconfont icon-password"></span>
                </template>
              </el-input>
            </el-form-item>
          </div>
          
          <!-- 验证码 -->
          <el-form-item prop="checkCode">
            <div class="check-code-panel">
              <el-input
                size="large"
                placeholder="请输入验证码"
                v-model="formData.checkCode"
                @keyup.enter="doSubmit"
              >
                <template #prefix>
                  <span class="iconfont icon-checkcode"></span>
                </template>
                <!-- 将验证码图片放在输入框内部 -->
                <template #suffix>
                  <img
                    :src="checkCodeInfo.checkCode"
                    class="check-code"
                    @click="changeCheckCode()"
                    style="width: 80px; height: 36px; cursor: pointer;"
                  />
                </template>
              </el-input>
            </div>
          </el-form-item>
          
          <!-- 登录按钮 -->
          <el-form-item class="bottom-btn">
            <el-button
              size="large"
              class="login-btn"
              @click="doSubmit"
            >
               {{ opType === 0 ? '注册' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </Dialog>
  </div>
</template>

<script setup>
import {
  ref,
  reactive,
  getCurrentInstance,
  nextTick,
  onMounted,
  onUpdated,
} from "vue";
import { useRouter, useRoute } from "vue-router";
import md5 from "js-md5";
const { proxy } = getCurrentInstance();
const router = useRouter();
const route = useRoute();

import { useLoginStore } from "@/stores/loginStore.js";
const loginStore = useLoginStore();

//验证码
const checkCodeInfo = ref({});
const changeCheckCode = async () => {
  let result = await proxy.Request({
    url: proxy.Api.checkCode,
  });
  if (!result) {
    return;
  }
  checkCodeInfo.value = result.data;
};

//登录，注册 弹出配置
const dialogConfig = ref({
  show: true,
});

const checkRePassword = (rule, value, callback) => {
  if (value !== formData.value.registerPassword) {
    callback(new Error(rule.message));
  } else {
    callback();
  }
};

// 0:注册 1:登录
const opType = ref(1);
const formData = ref({});
const formDataRef = ref();
const rules = {
  email: [
    { required: true, message: "请输入邮箱" },
    { validator: proxy.Verify.email, message: "请输入正确的邮箱" },
  ],
  password: [{ required: true, message: "请输入密码" }],
  nickName: [{ required: true, message: "请输入昵称" }],
  registerPassword: [
    { required: true, message: "请输入密码" },
    {
      validator: proxy.Verify.password,
      message: "密码只能是数字，字母，特殊字符 8-18位",
    },
  ],
  reRegisterPassword: [
    { required: true, message: "请再次输入密码" },
    {
      validator: checkRePassword,
      message: "两次输入的密码不一致",
    },
  ],
  checkCode: [{ required: true, message: "请输入图片验证码" }],
};

//重置表单
const resetForm = () => {
  changeCheckCode();
  nextTick(() => {
    formDataRef.value.resetFields();
    formData.value = {};
  });
};

// 登录、注册、重置密码  提交表单
const doSubmit = () => {
  formDataRef.value.validate(async (valid) => {
    if (!valid) {
      return;
    }
    let params = {};
    Object.assign(params, formData.value);
    params.checkCodeKey = checkCodeInfo.value.checkCodeKey;
    //登录
    if (opType.value == 1) {
      params.password = md5(params.password);
    }
    let result = await proxy.Request({
      url: opType.value == 0 ? proxy.Api.register : proxy.Api.login,
      params: params,
      errorCallback: () => {
        changeCheckCode();
      },
    });
    if (!result) {
      return;
    }
    //注册返回
    if (opType.value == 0) {
      proxy.Message.success("注册成功,请登录");
      showPanel(1);
    } else if (opType.value == 1) {
      proxy.Message.success("登录成功");
      loginStore.setLogin(false);
      loginStore.saveUserInfo(result.data);
    }
  });
};

const closeDialog = () => {
  dialogConfig.value.show = false;
  loginStore.setLogin(false);
};

const showPanel = (type) => {
  opType.value = type;
  if (loginStore.showLogin) {
    resetForm();
  }
};

onUpdated(() => {
  showPanel(1);
});

onMounted(() => {
  showPanel(1);
});
</script>

<style lang="scss">
.dialog-panel {
  display: flex;
  align-items: center;
  justify-content: space-around;
  position: relative;
  
  // 🎨 卡通主题色卡
  --cartoon-pink: #ff6b8a;
  --cartoon-blue: #6eb5ff;
  --cartoon-white: #fff;
  --cartoon-shadow: rgba(255, 107, 138, 0.2);
  
  background: linear-gradient(
   to bottom,
    #fff 0%,
    #ffd6e0 100%
  );
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 10px 30px var(--cartoon-shadow);
  

  .bg {
    width: 450px;
    height: 580px;
    overflow: hidden;
    position: relative;
    z-index: 1;
    
    img {
      width: 100%;
      transform: translateY(25px);
      opacity: 0.9;
      z-index: 1;
      position: relative;
      
      // 添加卡通阴影
      box-shadow: 
        0 4px 8px rgba(0, 0, 0, 0.1),
        inset 0 2px 4px rgba(255, 255, 255, 0.5);
    }
  }
  
  .login-register {
    width: 360px;
    position: relative;
    z-index: 1;
    padding: 30px 40px;
    
    // 卡通卡片
    background: var(--cartoon-white);
    border: 2px solid var(--cartoon-pink);
    border-radius: 16px;
    box-shadow: 
      0 8px 20px var(--cartoon-shadow),
      inset 0 1px 0 rgba(255, 255, 255, 0.8);
    
    .tab-panel {
      margin: 20px auto 25px;
      display: flex;
      width: 160px;
      font-size: 16px;
      align-items: center;
      justify-content: space-around;
      cursor: pointer;
      
      div {
        color: #999;
        transition: all 0.3s ease;
        font-weight: 500;
        position: relative;
        padding: 8px 16px;
        border-radius: 8px;
        user-select: none; // 防止文本选中
        
        &.active {
          color: var(--cartoon-pink);
          font-weight: 600;
          background: var(--cartoon-white);
          box-shadow: 0 2px 4px rgba(255, 107, 138, 0.1); // 增加轻微阴影提升立体感
                
          &::after {
            content: "";
            position: absolute;
            bottom: -2px;
            left: 50%;
            transform: translateX(-50%);
            width: 24px;
            height: 3px;
            background: var(--cartoon-pink);
            border-radius: 2px;
          }
        }
        
        &:hover {
          color: var(--cartoon-pink);
          background: rgba(255, 107, 138, 0.05);
        }
      }
    }
    
    // 卡通输入框
    .el-input__wrapper {
      background: var(--cartoon-white);
      border: 1.5px solid var(--cartoon-pink);
      border-radius: 12px;
      transition: all 0.3s ease;
      padding: 4px 14px;
      
      &:hover {
        border-color: var(--cartoon-pink);
        background: rgba(255, 255, 255, 0.9);
      }
      
      &.is-focus {
        border-color: var(--cartoon-pink);
        box-shadow: 
          0 0 0 4px rgba(255, 107, 138, 0.1),
          0 4px 12px rgba(255, 107, 138, 0.15) !important;
      }
      
      .el-input__inner {
        color: #333;
        font-size: 14px;
        font-weight: 400;
        
        &::placeholder {
          color: rgba(153, 153, 153, 0.5);
          font-weight: 400;
        }
      }
      
      .el-input__prefix {
        .iconfont {
          color: var(--cartoon-pink);
          font-size: 16px;
        }
      }
    }
    
    // 卡通按钮
    .login-btn {
      background: var(--simple-pink);
      border: none;
      border-radius: 12px;
      padding: 14px 0;
      font-size: 15px;
      font-weight: 600;
      letter-spacing: 1px;
      box-shadow: 
        0 4px 15px rgba(255, 107, 138, 0.25),
        0 2px 4px rgba(255, 107, 138, 0.1);
      transition: all 0.3s ease;
      width: 100%;  // 填充整个表单宽度
      margin-top: 10px;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 
          0 8px 25px rgba(255, 107, 138, 0.35),
          0 4px 8px rgba(255, 107, 138, 0.15);
      }
      
      &:active {
        transform: translateY(0);
        box-shadow: 
          0 2px 8px rgba(255, 107, 138, 0.2),
          0 1px 2px rgba(255, 107, 138, 0.1);
      }
    }
  }
}
</style>