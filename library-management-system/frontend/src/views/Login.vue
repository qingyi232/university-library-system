<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="bg-gradient"></div>
      <div class="floating-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
        <div class="shape shape-5"></div>
      </div>
    </div>
    
    <!-- 主要内容 -->
    <div class="login-content">
      <!-- Logo和标题 -->
      <div class="header-section">
        <div class="logo">
          <el-icon :size="60" class="logo-icon">
            <Reading />
          </el-icon>
        </div>
        <h1 class="title">高校图书馆管理系统</h1>
        <p class="subtitle">University Library Management System</p>
      </div>
      
      <!-- 登录表单 -->
      <div class="form-container">
        <div class="form-header">
          <div class="form-tabs">
            <div 
              class="tab-item" 
              :class="{ active: !isRegisterMode }"
              @click="isRegisterMode = false"
            >
              <el-icon><User /></el-icon>
              用户登录
            </div>
            <div 
              class="tab-item" 
              :class="{ active: isRegisterMode }"
              @click="isRegisterMode = true"
            >
              <el-icon><UserFilled /></el-icon>
              用户注册
            </div>
          </div>
        </div>
        
        <div class="form-content">
          <!-- 登录表单 -->
          <el-form 
            v-if="!isRegisterMode"
            ref="loginFormRef" 
            :model="loginForm" 
            :rules="loginRules" 
            class="login-form"
            size="large"
          >
            <el-form-item prop="username">
              <el-input 
                v-model="loginForm.username" 
                placeholder="请输入用户名" 
                :prefix-icon="User"
                clearable
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="loginForm.password" 
                type="password" 
                placeholder="请输入密码" 
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleLogin"
                clearable
              />
            </el-form-item>

            <!-- 角色选择（仅用于登录后界面跳转，实际权限由后端数据库决定） -->
            <el-form-item prop="role">
              <el-select 
                v-model="loginForm.role" 
                placeholder="请选择登录身份" 
                class="role-select"
                size="large"
              >
                <el-option value="ADMIN">
                  <el-icon style="margin-right: 8px;"><Setting /></el-icon>
                  系统管理员
                </el-option>
                <el-option value="LIBRARIAN">
                  <el-icon style="margin-right: 8px;"><Reading /></el-icon>
                  图书管理员
                </el-option>
                <el-option value="TEACHER">
                  <el-icon style="margin-right: 8px;"><User /></el-icon>
                  教师
                </el-option>
                <el-option value="STUDENT">
                  <el-icon style="margin-right: 8px;"><UserFilled /></el-icon>
                  学生
                </el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item class="remember-item">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <el-link type="primary" class="forgot-link">忘记密码？</el-link>
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                class="login-btn" 
                :loading="loginLoading"
                @click="handleLogin"
              >
                <template #loading>
                  <div class="custom-loading">
                    <svg class="circular" viewBox="-10, -10, 20, 20">
                      <path
                        class="path"
                        d="
                          M 0, -5
                          a 5,5 0 1,1 0,10
                          a 5,5 0 1,1 0,-10
                        "
                        style="
                          stroke: #409eff;
                          stroke-linecap: round;
                          animation: dash 1.5s ease-in-out infinite;
                        "
                      >
                      </path>
                    </svg>
                  </div>
                  <span style="margin-left: 10px;">登录中...</span>
                </template>
                <el-icon><Right /></el-icon>
                立即登录
              </el-button>
            </el-form-item>
          </el-form>
          
          <!-- 注册表单 -->
          <el-form 
            v-else
            ref="registerFormRef" 
            :model="registerForm" 
            :rules="registerRules" 
            class="register-form"
            size="large"
          >
            <el-form-item prop="username">
              <el-input 
                v-model="registerForm.username" 
                placeholder="请输入用户名" 
                :prefix-icon="User"
                clearable
              />
            </el-form-item>
            
            <el-form-item prop="email">
              <el-input 
                v-model="registerForm.email" 
                placeholder="请输入邮箱" 
                :prefix-icon="Message"
                clearable
              />
            </el-form-item>
            
            <el-form-item prop="phone">
              <el-input 
                v-model="registerForm.phone" 
                placeholder="请输入手机号" 
                :prefix-icon="Phone"
                clearable
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="registerForm.password" 
                type="password" 
                placeholder="请输入密码" 
                :prefix-icon="Lock"
                show-password
                clearable
              />
            </el-form-item>
            
            <el-form-item prop="confirmPassword">
              <el-input 
                v-model="registerForm.confirmPassword" 
                type="password" 
                placeholder="请确认密码" 
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleRegister"
                clearable
              />
            </el-form-item>

            <!-- 角色选择 -->
            <el-form-item prop="role">
              <el-select 
                v-model="registerForm.role" 
                placeholder="请选择注册身份" 
                class="role-select"
                size="large"
              >
                <el-option value="TEACHER">
                  <div style="display: flex; align-items: center; justify-content: space-between;">
                    <span>
                      <el-icon style="margin-right: 8px;"><User /></el-icon>
                      教师
                    </span>
                    <span style="color: #8492a6; font-size: 12px;">需要管理员审核</span>
                  </div>
                </el-option>
                <el-option value="STUDENT">
                  <div style="display: flex; align-items: center; justify-content: space-between;">
                    <span>
                      <el-icon style="margin-right: 8px;"><UserFilled /></el-icon>
                      学生
                    </span>
                    <span style="color: #8492a6; font-size: 12px;">自动激活</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>

            <!-- 额外信息根据角色显示 -->
            <el-form-item v-if="registerForm.role" prop="realName">
              <el-input 
                v-model="registerForm.realName" 
                placeholder="请输入真实姓名" 
                clearable
              />
            </el-form-item>

            <el-form-item v-if="registerForm.role" prop="department">
              <el-input 
                v-model="registerForm.department" 
                :placeholder="registerForm.role === 'TEACHER' ? '请输入所属学院' : '请输入专业/班级'" 
                clearable
              />
            </el-form-item>

            <el-form-item v-if="registerForm.role" prop="studentId">
              <el-input 
                v-model="registerForm.studentId" 
                :placeholder="registerForm.role === 'TEACHER' ? '请输入工号' : '请输入学号'" 
                clearable
              />
            </el-form-item>
            
            <el-form-item class="agree-item">
              <el-checkbox v-model="agreeTerms">
                我已阅读并同意
                <el-link type="primary">《服务条款》</el-link>
                和
                <el-link type="primary">《隐私政策》</el-link>
              </el-checkbox>
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                class="register-btn" 
                :loading="registerLoading"
                @click="handleRegister"
              >
                <template #loading>
                  <div class="custom-loading">
                    <svg class="circular" viewBox="-10, -10, 20, 20">
                      <path
                        class="path"
                        d="
                          M 0, -5
                          a 5,5 0 1,1 0,10
                          a 5,5 0 1,1 0,-10
                        "
                        style="
                          stroke: #409eff;
                          stroke-linecap: round;
                          animation: dash 1.5s ease-in-out infinite;
                        "
                      >
                      </path>
                    </svg>
                  </div>
                  <span style="margin-left: 10px;">注册中...</span>
                </template>
                <el-icon><Check /></el-icon>
                立即注册
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
      
      <!-- 底部信息 -->
      <div class="footer-section">
        <p class="copyright">
          © 2025 University Library Management System. All rights reserved.
        </p>
        <div class="footer-links">
          <el-link type="info">关于我们</el-link>
          <el-divider direction="vertical" />
          <el-link type="info">联系方式</el-link>
          <el-divider direction="vertical" />
          <el-link type="info">技术支持</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  User,
  Lock,
  Right,
  Check,
  Reading,
  UserFilled,
  Message,
  Phone,
  Setting
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const isRegisterMode = ref(false)
const loginLoading = ref(false)
const registerLoading = ref(false)
const rememberMe = ref(false)
const agreeTerms = ref(false)

// 表单引用
const loginFormRef = ref()
const registerFormRef = ref()

// 登录表单数据
const loginForm = reactive({
  username: '',
  password: '',
  role: ''
})

// 注册表单数据
const registerForm = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  role: '',
  realName: '',
  department: '',
  studentId: ''
})

// 登录表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择登录身份', trigger: 'change' }
  ]
}

// 注册表单验证规则
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
    { pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d@$!%*?&]{6,}$/, message: '密码必须包含大小写字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [
    { required: true, message: '请选择注册身份', trigger: 'change' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请输入所属部门', trigger: 'blur' }
  ],
  studentId: [
    { required: true, message: '请输入学号/工号', trigger: 'blur' }
  ]
}

// 处理登录
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate((valid) => {
    if (valid) {
      doLogin()
    }
  })
}

const doLogin = async () => {
  loginLoading.value = true
  
  try {
    await userStore.login(loginForm)
    
    // 校验选择的角色是否与账号实际角色匹配
    const actualRole = userStore.userRole
    if (loginForm.role && actualRole && loginForm.role !== actualRole) {
      userStore.logout()
      const roleNames = { ADMIN: '系统管理员', LIBRARIAN: '图书管理员', TEACHER: '教师', STUDENT: '学生' }
      ElMessage.error(`该账号是${roleNames[actualRole] || actualRole}，请选择正确的登录身份`)
      return
    }
    
    ElMessage.success('登录成功！')
    
    if (rememberMe.value) {
      localStorage.setItem('rememberedUsername', loginForm.username)
    } else {
      localStorage.removeItem('rememberedUsername')
    }
    
    if (actualRole === 'STUDENT') {
      router.push('/portal')
    } else {
      router.push('/dashboard')
    }
    
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loginLoading.value = false
  }
}

// 处理注册
const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  if (!agreeTerms.value) {
    ElMessage.warning('请先同意服务条款和隐私政策')
    return
  }
  
  await registerFormRef.value.validate((valid) => {
    if (valid) {
      doRegister()
    }
  })
}

const doRegister = async () => {
  registerLoading.value = true
  
  try {
    await userStore.register({
      username: registerForm.username,
      email: registerForm.email,
      phone: registerForm.phone,
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      realName: registerForm.realName,
      role: registerForm.role,
      department: registerForm.department,
      studentId: registerForm.studentId
    })
    
    ElMessage.success('注册成功！请登录')
    isRegisterMode.value = false
    
    // 清空注册表单
    Object.keys(registerForm).forEach(key => {
      registerForm[key] = ''
    })
    agreeTerms.value = false
    
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    registerLoading.value = false
  }
}

// 组件挂载时的处理
onMounted(() => {
  // 如果已经登录，跳转到主页
  if (userStore.isLoggedIn) {
    router.push('/')
    return
  }
  
  // 加载记住的用户名
  const rememberedUsername = localStorage.getItem('rememberedUsername')
  if (rememberedUsername) {
    loginForm.username = rememberedUsername
    rememberMe.value = true
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.login-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  @include vertical-center;
  
  // 背景装饰
  .background-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: -1;
    
    .bg-gradient {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
      
      // 添加网格效果
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background-image: 
          linear-gradient(rgba(212, 175, 55, 0.03) 1px, transparent 1px),
          linear-gradient(90deg, rgba(212, 175, 55, 0.03) 1px, transparent 1px);
        background-size: 50px 50px;
      }
      
      // 添加光晕效果
      &::after {
        content: '';
        position: absolute;
        top: -50%;
        left: -50%;
        width: 200%;
        height: 200%;
        background: radial-gradient(circle, rgba(212, 175, 55, 0.1) 0%, transparent 70%);
        animation: glow 8s ease-in-out infinite;
      }
    }
    
    .floating-shapes {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      
      .shape {
        position: absolute;
        border-radius: 50%;
        background: linear-gradient(135deg, rgba(212, 175, 55, 0.15), rgba(244, 208, 63, 0.08));
        backdrop-filter: blur(10px);
        border: 1px solid rgba(212, 175, 55, 0.2);
        animation: float 6s ease-in-out infinite;
        
        &.shape-1 {
          width: 100px;
          height: 100px;
          top: 10%;
          left: 10%;
          animation-delay: 0s;
        }
        
        &.shape-2 {
          width: 150px;
          height: 150px;
          top: 20%;
          right: 15%;
          animation-delay: 1s;
        }
        
        &.shape-3 {
          width: 80px;
          height: 80px;
          bottom: 30%;
          left: 20%;
          animation-delay: 2s;
        }
        
        &.shape-4 {
          width: 120px;
          height: 120px;
          bottom: 20%;
          right: 10%;
          animation-delay: 3s;
        }
        
        &.shape-5 {
          width: 60px;
          height: 60px;
          top: 50%;
          left: 5%;
          animation-delay: 4s;
        }
      }
    }
  }
  
  // 主要内容
  .login-content {
    width: 100%;
    max-width: 450px;
    padding: $spacing-xl;
    
    // Logo和标题部分
    .header-section {
      text-align: center;
      margin-bottom: $spacing-xl;
      
      .logo {
        margin-bottom: $spacing-md;
        
        .logo-icon {
          color: #D4AF37;
          filter: drop-shadow(0 4px 12px rgba(212, 175, 55, 0.5));
        }
      }
      
      .title {
        font-size: $font-size-extra-large + 6px;
        font-weight: 700;
        background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 50%, #D4AF37 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
        margin: 0 0 $spacing-sm 0;
        text-shadow: none;
        letter-spacing: 2px;
      }
      
      .subtitle {
        font-size: $font-size-base;
        color: rgba(212, 175, 55, 0.7);
        margin: 0;
        font-weight: 300;
        letter-spacing: 2px;
        text-transform: uppercase;
      }
    }
    
    // 表单容器
    .form-container {
      @include card-style($spacing-xl, 16px);
      background: rgba(26, 26, 46, 0.7);
      backdrop-filter: blur(20px);
      border: 1px solid rgba(212, 175, 55, 0.2);
      box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4), 
                  0 0 0 1px rgba(212, 175, 55, 0.1) inset;
      
      .form-header {
        margin-bottom: $spacing-lg;
        
        .form-tabs {
          display: flex;
          border-radius: 12px;
          background: rgba(15, 52, 96, 0.3);
          padding: 4px;
          border: 1px solid rgba(212, 175, 55, 0.1);
          
          .tab-item {
            flex: 1;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: $spacing-sm $spacing-md;
            border-radius: 8px;
            cursor: pointer;
            transition: $transition-base;
            color: rgba(212, 175, 55, 0.6);
            font-weight: 500;
            
            .el-icon {
              margin-right: $spacing-xs;
            }
            
            &.active {
              background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
              color: #1a1a2e;
              box-shadow: 0 4px 12px rgba(212, 175, 55, 0.3);
              font-weight: 600;
            }
            
            &:hover:not(.active) {
              color: #D4AF37;
              background: rgba(212, 175, 55, 0.1);
            }
          }
        }
      }
      
      .form-content {
        .login-form,
        .register-form {
          .el-form-item {
            margin-bottom: $spacing-md + 4px;
            
            .el-input {
              :deep(.el-input__wrapper) {
                background: rgba(15, 52, 96, 0.3);
                border: 1px solid rgba(212, 175, 55, 0.2);
                border-radius: 8px;
                box-shadow: none;
                transition: $transition-base;
                
                .el-input__inner {
                  color: #ffffff;
                  
                  &::placeholder {
                    color: rgba(212, 175, 55, 0.4);
                  }
                }
                
                .el-input__prefix,
                .el-input__suffix {
                  color: rgba(212, 175, 55, 0.6);
                }
                
                &:hover {
                  border-color: #D4AF37;
                  background: rgba(15, 52, 96, 0.5);
                }
                
                &.is-focus {
                  border-color: #D4AF37;
                  box-shadow: 0 0 0 2px rgba(212, 175, 55, 0.2);
                  background: rgba(15, 52, 96, 0.5);
                }
              }
            }
          }
          
          .remember-item,
          .agree-item {
            .el-form-item__content {
              display: flex;
              justify-content: space-between;
              align-items: center;
            }
            
            .el-checkbox {
              :deep(.el-checkbox__label) {
                color: rgba(212, 175, 55, 0.8);
                font-size: $font-size-small;
              }
              
              :deep(.el-checkbox__inner) {
                background-color: rgba(15, 52, 96, 0.3);
                border-color: rgba(212, 175, 55, 0.3);
              }
              
              :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
                background-color: #D4AF37;
                border-color: #D4AF37;
              }
            }
            
            .forgot-link {
              font-size: $font-size-small;
              color: #D4AF37;
              
              &:hover {
                color: #F4D03F;
              }
            }
            
            .el-link {
              color: #D4AF37;
              
              &:hover {
                color: #F4D03F;
              }
            }
          }
          
          .login-btn,
          .register-btn {
            width: 100%;
            height: 48px;
            font-size: $font-size-medium;
            font-weight: 600;
            border-radius: 12px;
            background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
            border: none;
            color: #1a1a2e;
            box-shadow: 0 4px 15px rgba(212, 175, 55, 0.4);
            transition: all 0.3s ease;
            
            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 6px 20px rgba(212, 175, 55, 0.6);
              background: linear-gradient(135deg, #F4D03F 0%, #D4AF37 100%);
            }
            
            &:active {
              transform: translateY(0);
            }
            
            .el-icon {
              margin-left: $spacing-xs;
            }
          }
        }
      }
    }
    
    // 底部信息
    .footer-section {
      margin-top: $spacing-xl;
      text-align: center;
      
      .copyright {
        color: rgba(212, 175, 55, 0.5);
        font-size: $font-size-small;
        margin-bottom: $spacing-sm;
      }
      
      .footer-links {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: $spacing-sm;
        
        .el-link {
          font-size: $font-size-small;
          color: rgba(212, 175, 55, 0.6);
          
          &:hover {
            color: #D4AF37;
          }
        }
        
        .el-divider {
          margin: 0;
          border-color: rgba(212, 175, 55, 0.3);
        }
      }
    }
  }
}

// 浮动动画
@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
  }
  33% {
    transform: translateY(-30px) rotate(120deg);
  }
  66% {
    transform: translateY(30px) rotate(240deg);
  }
}

// 光晕动画
@keyframes glow {
  0%, 100% {
    opacity: 0.3;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 0.6;
    transform: translate(-50%, -50%) scale(1.1);
  }
}

// 自定义加载动画
.custom-loading {
  display: inline-block;
  
  .circular {
    width: 18px;
    height: 18px;
    animation: loading-rotate 2s linear infinite;
  }
  
  .path {
    animation: loading-dash 1.5s ease-in-out infinite;
    stroke-dasharray: 90, 150;
    stroke-dashoffset: 0;
    stroke-width: 2;
    stroke: currentColor;
    stroke-linecap: round;
  }
}

@keyframes loading-rotate {
  to {
    transform: rotate(360deg);
  }
}

@keyframes loading-dash {
  0% {
    stroke-dasharray: 1, 200;
    stroke-dashoffset: 0;
  }
  50% {
    stroke-dasharray: 90, 200;
    stroke-dashoffset: -35px;
  }
  100% {
    stroke-dasharray: 90, 200;
    stroke-dashoffset: -124px;
  }
}

// 响应式适配
@include respond-to(mobile) {
  .login-container {
    padding: $spacing-md;
    
    .login-content {
      max-width: 100%;
      padding: $spacing-lg;
      
      .form-container {
        padding: $spacing-lg;
      }
      
      .header-section {
        .title {
          font-size: $font-size-large + 2px;
        }
      }
    }
  }
}
</style>
