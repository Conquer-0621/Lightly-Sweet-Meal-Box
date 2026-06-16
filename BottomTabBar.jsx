/**
 * 统一 API 请求客户端
 * 基于 axios 封装，包含请求/响应拦截器
 */
import axios from 'axios';

// 创建 axios 实例
const request = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// ============================================================
// 请求拦截器
// ============================================================
request.interceptors.request.use(
  (config) => {
    // 从 localStorage 读取 Token（兼容 uni-app 和 H5）
    let token = null;
    try {
      // 优先尝试 uni-app 环境
      if (typeof uni !== 'undefined' && uni.getStorageSync) {
        token = uni.getStorageSync('token');
      }
    } catch (e) {
      // uni 不存在，忽略
    }
    
    // 如果 uni 没有获取到，尝试 localStorage（H5 环境）
    if (!token && typeof localStorage !== 'undefined') {
      token = localStorage.getItem('token');
    }
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    console.error('【请求拦截器】请求配置错误:', error);
    return Promise.reject(error);
  }
);

// ============================================================
// 响应拦截器
// ============================================================
request.interceptors.response.use(
  (response) => {
    // 统一处理成功响应
    const { data, status } = response;
    
    // 如果后端返回的错误码
    if (data.code && data.code !== 200 && data.code !== 0) {
      return Promise.reject({
        message: data.message || '请求失败',
        code: data.code,
        data: data.data
      });
    }
    
    return data;
  },
  async (error) => {
    // 统一处理错误响应
    const { response, config } = error;
    
    // ========== 深度日志：撕掉错误面具 ==========
    console.error('='.repeat(50));
    console.error('🚨 HTTP 请求错误 - 原始信息');
    console.error('❌ 真实 HTTP 状态码:', response?.status);
    console.error('❌ 后端返回的详细报错:', response?.data);
    console.error('❌ 请求的具体 URL 是:', config?.url);
    console.error('❌ 请求 Method:', config?.method);
    console.error('❌ 请求 Body:', config?.data);
    console.error('❌ 请求 Headers:', config?.headers);
    console.error('='.repeat(50));
    
    if (!response) {
      // 网络错误或请求被取消
      console.error('【网络错误】没有收到服务器响应，可能是网络断开或 CORS 问题');
      return Promise.reject({
        message: '网络连接失败，请检查网络',
        code: -1,
        _raw: error  // 保留原始错误对象便于调试
      });
    }
    
    const { status, data } = response;
    
    switch (status) {
      case 400:
        console.error('【400 错误】参数错误');
        return Promise.reject({
          message: data?.message || '参数错误',
          code: 400,
          _raw: { status, data }
        });
        
      case 401:
        // 【关键修复】排除登录/注册请求，让后端真实错误信息透传
        const isAuthRequest = config?.url?.includes('/auth/login') || 
                              config?.url?.includes('/auth/register');
        
        if (isAuthRequest) {
          // 登录/注册请求的 401 不拦截，直接抛出后端原始错误
          console.error('【401 错误】登录/注册失败，后端返回:', data?.message);
          return Promise.reject({
            message: data?.message || '登录失败，请检查账号密码',
            code: 401,
            _raw: { status, data }
          });
        }
        
        console.error('【401 错误】Token 过期或无效');
        // 清理 Token（兼容 uni-app 和 H5）
        try {
          if (typeof uni !== 'undefined' && uni.removeStorageSync) {
            uni.removeStorageSync('token');
          }
        } catch (e) {
          // uni 不存在，忽略
        }
        localStorage.removeItem('token');
        if (typeof window !== 'undefined') {
          window.location.href = '/#/pages/auth/index';
        }
        return Promise.reject({
          message: '登录已过期，请重新登录',
          code: 401,
          _raw: { status, data }
        });
        
      case 403:
        console.error('【403 错误】无权限访问');
        return Promise.reject({
          message: data?.message || '无访问权限',
          code: 403,
          _raw: { status, data }
        });
        
      case 404:
        console.error('【404 错误】请求资源不存在 - 请检查接口路径是否正确');
        return Promise.reject({
          message: data?.message || '请求资源不存在 (404)',
          code: 404,
          _raw: { status, data }
        });
        
      case 500:
        console.error('【500 错误】服务器内部错误 - 后端代码可能崩溃');
        return Promise.reject({
          message: data?.message || '服务器错误，请稍后重试 (500)',
          code: 500,
          _raw: { status, data }
        });
        
      default:
        console.error(`【${status} 错误】未知错误类型`);
        return Promise.reject({
          message: data?.message || `请求失败 (${status})`,
          code: status,
          _raw: { status, data }
        });
    }
  }
);

// ============================================================
// 导出各模块 API（RESTful 封装）
// ============================================================

// 认证模块
export const authAPI = {
  // 用户登录
  login: (data) => request.post('/auth/login', data),
  
  // 用户注册
  register: (data) => request.post('/auth/register', data),
  
  // 获取当前登录用户信息
  getMe: () => request.get('/auth/me'),
  
  // 刷新 Token
  refreshToken: () => request.post('/auth/refresh'),
  
  // 退出登录（服务端登出）
  logout: () => request.post('/auth/logout')
};

// 用户模块
export const userAPI = {
  // 获取用户资料
  getProfile: () => request.get('/user/profile'),
  
  // 更新用户资料（头像、昵称、性别等）
  updateProfile: (data) => request.put('/user/profile', data),
  
  // 更新身体指标（身高、体重）
  updateBodyMetrics: (data) => request.put('/user/body-metrics', data),
  
  // 更新健康目标（热量、GI值等）
  updateGoals: (data) => request.put('/user/goals', data),
  
  // 获取打卡记录
  getCheckInRecords: () => request.get('/user/checkin/records'),
  
  // 每日打卡
  submitCheckIn: () => request.post('/user/checkin'),
  
  // 获取用户统计数据
  getStats: () => request.get('/user/stats')
};

// 收藏模块
export const favoriteAPI = {
  // 获取收藏列表
  getFavorites: () => request.get('/user/favorites'),
  
  // 添加收藏
  addFavorite: (recipeId) => request.post(`/user/favorites/${recipeId}`),
  
  // 移除收藏
  removeFavorite: (recipeId) => request.delete(`/user/favorites/${recipeId}`),
  
  // 检查是否已收藏
  checkFavorite: (recipeId) => request.get(`/user/favorites/check/${recipeId}`)
};

// 食谱模块
export const recipeAPI = {
  // 获取食谱列表
  getList: (params) => request.get('/recipes', { params }),
  
  // 获取食谱详情
  getDetail: (id) => request.get(`/recipes/${id}`),
  
  // 搜索食谱
  search: (params) => request.get('/recipes/search', { params }),
  
  // 智能推荐
  recommend: (data) => request.post('/recipes/recommend', data),
  
  // 获取热门食谱
  getPopular: () => request.get('/recipes/popular'),
  
  // 获取食材匹配的食谱
  matchByIngredients: (ingredients) => 
    request.post('/recipes/match', { ingredients })
};

// 食材模块
export const ingredientAPI = {
  // 获取所有食材
  getAll: () => request.get('/ingredients'),
  
  // 搜索食材
  search: (keyword) => request.get('/ingredients/search', { params: { q: keyword } }),
  
  // 获取分类列表
  getCategories: () => request.get('/ingredients/categories')
};

// 每日记录模块
export const recordAPI = {
  // 获取指定日期的记录
  getByDate: (date) => request.get(`/records/${date}`),
  
  // 添加食谱到餐次
  addRecipe: (data) => request.post('/records/add-recipe', data),
  
  // 从餐次移除食谱
  removeRecipe: (data) => request.delete('/records/remove-recipe', { data }),
  
  // 获取日期范围内的记录
  getRange: (startDate, endDate) => 
    request.get('/records/range', { params: { startDate, endDate } })
};

export default request;
