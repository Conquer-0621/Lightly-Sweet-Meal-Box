/**
 * API 服务层
 * 封装所有与后端的 HTTP 请求
 */
import axios from 'axios';

// 创建 axios 实例
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:3002/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器 - 添加 Token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// 响应拦截器 - 处理错误
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      // Token 过期，移除本地存储
      localStorage.removeItem('token');
      // 可以触发重新登录
      window.location.href = '/login';
    }
    return Promise.reject(error.response?.data || error);
  }
);

// ==================== 认证 API ====================

export const authAPI = {
  // 注册
  register: (data) => api.post('/auth/register', data),
  
  // 登录
  login: (data) => api.post('/auth/login', data),
  
  // 获取当前用户
  getMe: () => api.get('/auth/me')
};

// ==================== 食材 API ====================

export const ingredientAPI = {
  // 获取所有食材
  getAll: () => api.get('/ingredients'),
  
  // 搜索食材
  search: (keyword) => api.get('/ingredients/search', { params: { q: keyword } }),
  
  // 获取分类列表
  getCategories: () => api.get('/ingredients/categories/list')
};

// ==================== 食谱 API ====================

export const recipeAPI = {
  // 获取所有食谱
  getAll: (params) => api.get('/recipes', { params }),
  
  // 获取食谱详情
  getById: (id) => api.get(`/recipes/${id}`),
  
  // 搜索食谱
  search: (params) => api.get('/recipes/search', { params }),
  
  // 获取热门食谱
  getPopular: () => api.get('/recipes/popular'),
  
  /**
   * 根据食材获取推荐菜谱（Node.js + MongoDB 本地数据）
   * @param {string[]} ingredients - 食材数组（如["三文鱼", "西兰花"]）
   * @param {string} mealTime - 餐次（如"breakfast"、"lunch"、"afternoonTea"、"dinner"）
   */
  recommend: (ingredients, mealTime = '') => 
    api.post('/recipes/recommend', { 
      selectedIngredients: ingredients,
      mealTime
    })
};

// ==================== 用户 API ====================

export const userAPI = {
  // 获取用户资料
  getProfile: () => api.get('/user/profile'),
  
  // 更新用户资料
  updateProfile: (data) => api.put('/user/profile', data),
  
  // 获取健康统计
  getStats: () => api.get('/user/stats'),
  
  // 添加收藏
  addFavorite: (recipeId) => api.post(`/user/favorites/${recipeId}`),
  
  // 移除收藏
  removeFavorite: (recipeId) => api.delete(`/user/favorites/${recipeId}`)
};

export default api;
