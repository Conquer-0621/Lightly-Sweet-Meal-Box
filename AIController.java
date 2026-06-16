import React, { useState, useEffect, useMemo } from 'react';
import { Check, Search, X, Leaf, RefreshCw, Loader2, SlidersHorizontal } from 'lucide-react';
import useMealStore, { getBeijingDate } from '../../store/useMealStore';
import { ingredientAPI, recipeAPI } from '../../api';
import RecipeDetailModal from '../RecipeDetailModal';

// ============================================================
// 智能关键字配图映射（Smart Image Mapping）
// 基于菜名关键字匹配精美 Unsplash 美食图片
// ============================================================
const IMAGE_MAP = [
  // 🥚 蛋类
  { keywords: ['蛋', '蛋卷', '蛋饼', '蒸蛋'], url: 'https://images.unsplash.com/photo-1482049016gy-96d4d48gd6f7?auto=format&fit=crop&w=500&q=60' },
  // 🥩 牛肉
  { keywords: ['牛', '牛肉', '牛排', '牛腩', '肥牛'], url: 'https://images.unsplash.com/photo-1546833998-877b37c2e5c6?auto=format&fit=crop&w=500&q=60' },
  // 🍗 鸡肉
  { keywords: ['鸡', '鸡肉', '鸡胸', '鸡腿', '烧鸡', '炸鸡', '白斩鸡'], url: 'https://images.unsplash.com/photo-1598103442097-8b74394b95c7?auto=format&fit=crop&w=500&q=60' },
  // 🦐 虾类
  { keywords: ['虾', '虾仁', '鲜虾', '大虾'], url: 'https://images.unsplash.com/photo-1565680018434-b513d5e5fd47?auto=format&fit=crop&w=500&q=60' },
  // 🐟 鱼肉
  { keywords: ['鱼', '三文鱼', '鲈鱼', '鳕鱼', '金枪鱼', '鲳鱼'], url: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?auto=format&fit=crop&w=500&q=60' },
  // 🥦 西兰花/蔬菜
  { keywords: ['西兰花', '花菜', '菜花'], url: 'https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?auto=format&fit=crop&w=500&q=60' },
  // 🥕 胡萝卜
  { keywords: ['胡萝卜', '萝卜'], url: 'https://images.unsplash.com/photo-1598170845058-32b9d6a5da37?auto=format&fit=crop&w=500&q=60' },
  // 🍅 番茄
  { keywords: ['番茄', '西红柿'], url: 'https://images.unsplash.com/photo-1546470427-227c7a715614?auto=format&fit=crop&w=500&q=60' },
  // 🥒 黄瓜
  { keywords: ['黄瓜'], url: 'https://images.unsplash.com/photo-1449300079323-02e209d9d3a6?auto=format&fit=crop&w=500&q=60' },
  // 🍜 面食
  { keywords: ['面', '面条', '意面', '拉面', '挂面', '凉面', '炒面'], url: 'https://images.unsplash.com/photo-1612929633738-8fe44f7ec841?auto=format&fit=crop&w=500&q=60' },
  // 🍲 汤/羹
  { keywords: ['汤', '羹', '煲'], url: 'https://images.unsplash.com/photo-1547592166-23ac45744acd?auto=format&fit=crop&w=500&q=60' },
  // 🥗 沙拉
  { keywords: ['沙拉', '凉拌'], url: 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=500&q=60' },
  // 🍠 红薯/薯类
  { keywords: ['红薯', '地瓜', '紫薯', '红薯'], url: 'https://images.unsplash.com/photo-1591914183016-8b6f9e5b3c4e?auto=format&fit=crop&w=500&q=60' },
  // 🥑 牛油果
  { keywords: ['牛油果', '酪梨'], url: 'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?auto=format&fit=crop&w=500&q=60' },
  // 🍚 米饭/主食
  { keywords: ['饭', '粥', '炒饭', '盖饭', '烩饭'], url: 'https://images.unsplash.com/photo-1516684732162-798a0062be99?auto=format&fit=crop&w=500&q=60' },
  // 🥬 绿叶菜
  { keywords: ['菠菜', '青菜', '白菜', '生菜', '油麦菜'], url: 'https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=500&q=60' },
  // 🍳 煎炒类
  { keywords: ['炒', '煎', '烤', '焗'], url: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=500&q=60' },
  // 🫘 豆腐
  { keywords: ['豆腐'], url: 'https://images.unsplash.com/photo-1581993472129-2c37b5e4a9f7?auto=format&fit=crop&w=500&q=60' },
  // 🍯 燕麦/藜麦
  { keywords: ['燕麦', '藜麦', '荞麦', '全麦'], url: 'https://images.unsplash.com/photo-1517673132405-a56a62b18caf?auto=format&fit=crop&w=500&q=60' },
];

// 兜底精美健康轻食图（绝不使用灰色占位符）
const FALLBACK_IMAGE = 'https://images.unsplash.com/photo-1490645935967-10de6ba17061?auto=format&fit=crop&w=500&q=60';

/**
 * 工具函数：获取菜谱名称（兼容多种字段名）
 * @param {Object} recipe - 菜谱对象
 * @returns {string} 菜谱名称
 */
export function getRecipeName(recipe) {
  return recipe?.name || recipe?.cp_name || recipe?.title || '未命名菜谱';
}

/**
 * 工具函数：获取菜谱唯一标识（兼容多种字段名）
 * @param {Object} recipe - 菜谱对象
 * @returns {string} 菜谱 ID
 */
export function getRecipeId(recipe) {
  return recipe?.id || recipe?._id || recipe?.name || recipe?.title || '';
}

/**
 * 智能配图：根据菜名关键字匹配精美 Unsplash 美食图片
 * @param {string} name - 菜名或 cp_name
 * @param {string} existingImage - API 原图 URL（有真实图片时优先使用）
 * @returns {string} 图片 URL
 */
export function smartGetImage(name, existingImage) {
  // 优先使用 API 返回的真实图片
  if (existingImage && existingImage.trim()) return existingImage;

  if (!name) return FALLBACK_IMAGE;

  const upperName = name.toUpperCase();
  for (const item of IMAGE_MAP) {
    for (const kw of item.keywords) {
      if (upperName.includes(kw.toUpperCase())) {
        return item.url;
      }
    }
  }
  return FALLBACK_IMAGE;
}

// ============================================================
// 初始食材 Mock 数据（API 失败时兜底，保证列表始终可用）
// ============================================================
const INITIAL_INGREDIENTS = [
  { id: 1,  name: '鸡蛋',    category: '肉蛋' },
  { id: 2,  name: '鸡胸肉',  category: '肉蛋' },
  { id: 3,  name: '三文鱼',  category: '肉蛋' },
  { id: 4,  name: '牛肉',    category: '肉蛋' },
  { id: 5,  name: '虾仁',    category: '肉蛋' },
  { id: 6,  name: '西兰花',  category: '蔬菜' },
  { id: 7,  name: '菠菜',    category: '蔬菜' },
  { id: 8,  name: '番茄',    category: '蔬菜' },
  { id: 9,  name: '胡萝卜',  category: '蔬菜' },
  { id: 10, name: '黄瓜',    category: '蔬菜' },
  { id: 11, name: '香菇',    category: '蔬菜' },
  { id: 12, name: '豆腐',    category: '蔬菜' },
  { id: 13, name: '藜麦',    category: '主食' },
  { id: 14, name: '燕麦',    category: '主食' },
  { id: 15, name: '紫薯',    category: '主食' },
  { id: 16, name: '荞麦',    category: '主食' },
  { id: 17, name: '牛油果',  category: '水果' },
  { id: 18, name: '蓝莓',    category: '水果' },
  { id: 19, name: '苹果',    category: '水果' },
  { id: 20, name: '柠檬',    category: '水果' },
];

// ============================================================
// 使用 Node.js 后端食谱推荐 API
// ============================================================
async function fetchRecipesByIngredients(ingredientNames, mealTime = '') {
  console.log('[API Request] 选中食材:', ingredientNames, '餐次:', mealTime);
  
  // 验证食材列表
  if (!ingredientNames || ingredientNames.length === 0) {
    console.warn('[API Warn] 未选择食材');
    return [];
  }
  
  try {
    // 传递食材数组和餐次给后端
    const result = await recipeAPI.recommend(ingredientNames, mealTime);
    console.log('[API Response] 后端返回:', result);
    
    // 适配 Node.js 后端返回格式: { success, data: { recipes, stats } }
    if (result?.success && result?.data?.recipes) {
      const recipes = result.data.recipes;
      console.log('[API Response] 食谱数量:', recipes.length);
      return recipes;
    }
    
    // 检查错误消息
    if (result?.message) {
      throw new Error(result.message);
    }
    
    console.warn('[API Warn] 返回数据格式异常，返回空列表');
    console.log('[API Warn] 原始响应:', result);
    return [];
  } catch (networkErr) {
    console.error('[API Error] 请求失败:', networkErr);
    // 向上抛出错误，让 UI 层处理显示
    throw new Error(networkErr.message || '获取推荐失败，请检查网络连接');
  }
}

// 根据菜名估算GI值（安全版本：name 可能为 undefined/null）
function estimateGI(name) {
  if (!name) return 45;
  const lowGI = ['西兰花', '菠菜', '三文鱼', '鸡胸', '豆腐', '藜麦', '燕麦', '紫薯', '荞麦', '虾', '牛肉'];
  const midGI = ['鸡蛋', '番茄', '黄瓜', '胡萝卜', '香菇', '蘑菇', '牛油果', '柠檬'];
  if (lowGI.some((w) => name.includes(w))) return 35;
  if (midGI.some((w) => name.includes(w))) return 55;
  return 45;
}

// 根据菜名估算热量(kcal)（安全版本：name 可能为 undefined/null）
function estimateCalories(name) {
  if (!name) return 180;
  const map = {
    '番茄炒蛋': 180, '鸡蛋': 150, '三文鱼': 280, '藜麦': 220,
    '鸡胸': 165, '西兰花': 55, '沙拉': 120, '牛油果': 160,
    '紫薯': 130, '燕麦': 150, '虾': 100, '牛肉': 250,
  };
  for (const [key, val] of Object.entries(map)) {
    if (name.includes(key)) return val;
  }
  return 180;
}

// ============================================================
// 步骤条组件
// ============================================================
const StepIndicator = ({ currentStep }) => {
  const steps = [
    { num: 1, label: '选择食材' },
    { num: 2, label: '选择餐次' },
    { num: 3, label: '推荐食材' },
  ];
  return (
    <div className="flex items-center justify-center gap-2 py-3 px-4">
      {steps.map((step, idx) => (
        <React.Fragment key={step.num}>
          <div className="flex items-center gap-1.5">
            <div className={`w-6 h-6 rounded-full flex items-center justify-center text-xs font-bold transition-all duration-300 ${
              currentStep >= step.num
                ? 'bg-emerald-500 text-white scale-105'
                : 'bg-gray-200 text-gray-400'
            }`}>
              {currentStep > step.num ? <Check size={14} /> : step.num}
            </div>
            <span className={`text-xs font-medium ${currentStep >= step.num ? 'text-emerald-600' : 'text-gray-400'}`}>
              {step.label}
            </span>
          </div>
          {idx < 2 && (
            <div className={`w-8 h-0.5 rounded-full transition-all duration-500 ${
              currentStep > step.num ? 'bg-emerald-400' : 'bg-gray-200'
            }`} />
          )}
        </React.Fragment>
      ))}
    </div>
  );
};

// ============================================================
// 主组件
// ============================================================
export default function IngredientPage() {
  // ----------- 本地状态 -----------
  const [currentStep, setCurrentStep] = useState(1);       // 三步控制
  const [selectedMealTime, setSelectedMealTime] = useState(''); // 所选餐次
  const [searchQuery, setSearchQuery] = useState('');        // 搜索关键词
  const [activeCategory, setActiveCategory] = useState('全部'); // 当前分类
  const [pageIngredients, setPageIngredients] = useState([]); // 食材列表
  const [apiRecipes, setApiRecipes] = useState([]);          // API返回的食谱
  const [isLoading, setIsLoading] = useState(false);         // Loading态
  const [fetchError, setFetchError] = useState('');          // 错误信息
  const [addingToMeal, setAddingToMeal] = useState(null);     // 正在添加的食谱ID
  const [activeRecipe, setActiveRecipe] = useState(null);     // 当前打开详情的菜谱

  // ----------- 全局 Store -----------
  const {
    selectedIngredients,
    toggleIngredient,
    clearIngredients,
    addRecipeToMeal,
    records,
    showToast,
    setSubmitStep,
  } = useMealStore();

  // ----------- 加载食材列表（API 失败则使用本地 mock 数据兜底） -----------
  useEffect(() => {
    const load = async () => {
      try {
        const res = await ingredientAPI.getAll();
        const data = res?.data || res || [];
        if (Array.isArray(data) && data.length > 0) {
          setPageIngredients(data.map((item) => ({
            id: item.id || item._id || item.name,
            name: item.name,
            category: item.category || '其他',
          })));
        } else {
          // API 返回空 → 启用本地 mock 数据
          setPageIngredients(INITIAL_INGREDIENTS);
        }
      } catch (err) {
        console.error('获取食材失败，使用本地数据兜底', err);
        setPageIngredients(INITIAL_INGREDIENTS);
      }
    };
    load();
  }, []);

  // ----------- 步骤1 → 步骤2：提交食材，选择餐次 -----------
  const handleSubmitIngredients = () => {
    if (selectedIngredients.length === 0) {
      showToast('请至少选择一种食材', 'info');
      return;
    }
    setCurrentStep(2);
  };

  // ----------- 步骤2 → 步骤3：选择餐次，调API -----------
  const handleSelectMealTime = async (mealType) => {
    setSelectedMealTime(mealType);
    setCurrentStep(3);
    // 修复：直接传递 mealType 而不是依赖异步的 state
    await loadRecipesFromAPI(mealType);
  };

  // ----------- 调真实 API -----------
  const loadRecipesFromAPI = async (mealTime = '') => {
    setIsLoading(true);
    setFetchError('');
    try {
      const ingredientNames = selectedIngredients.map((i) => i?.name || '').filter(Boolean);
      console.log('[Step3] 选中食材列表:', selectedIngredients);
      console.log('[Step3] 搜索关键词数组:', ingredientNames);
      console.log('[Step3] 选中的餐次:', mealTime);
      const recipes = await fetchRecipesByIngredients(ingredientNames, mealTime);
      console.log('[Step3] API 返回食谱数量:', recipes.length);
      setApiRecipes(recipes);
    } catch (err) {
      console.error('[Step3] API 请求失败:', err);
      setFetchError(err.message || '获取推荐失败，请检查网络');
    } finally {
      setIsLoading(false);
    }
  };

  // ----------- 打开菜谱详情 -----------
  const handleOpenDetail = (recipe) => {
    setActiveRecipe(recipe);
  };


  // ----------- 添加到餐次 -----------
  const handleAddToMeal = (recipe) => {
    console.log("🟢 点击添加按钮! 参数:", { recipe, mealType: selectedMealTime, selectedDate: getBeijingDate() });
    
    if (!selectedMealTime) {
      showToast('请先选择目标餐次', 'info');
      return;
    }
    const recipeId = getRecipeId(recipe);
    const todayDate = getBeijingDate();
    console.log("📋 准备添加 - 食谱ID:", recipeId, "日期:", todayDate, "餐次:", selectedMealTime);
    
    // 防止重复添加
    if (records[todayDate]?.[selectedMealTime]?.some((r) => getRecipeId(r) === recipeId)) {
      showToast('该食谱已在当前餐次中', 'info');
      return;
    }
    setAddingToMeal(recipeId);
    console.log("📤 调用 Store.addRecipeToMeal(", todayDate, selectedMealTime, recipe, ")");
    addRecipeToMeal(todayDate, selectedMealTime, recipe);
    const mealLabel = { breakfast: '早餐', lunch: '午餐', afternoonTea: '下午茶', dinner: '晚餐' }[selectedMealTime] || selectedMealTime;
    showToast(`✅ 已添加"${getRecipeName(recipe)}"至${mealLabel}，可在记录页查看`, 'success');
    setTimeout(() => setAddingToMeal(null), 800);
  };

  // ----------- 重置 -----------
  const handleReset = () => {
    setCurrentStep(1);
    setSelectedMealTime('');
    setApiRecipes([]);
    setFetchError('');
    clearIngredients();
    setSubmitStep(1);
  };

  // ----------- 分类映射 -----------
  const categoryIcons = {
    '主食': '🍚', '蔬菜': '🥬', '水果': '🍎', '肉蛋': '🥚',
    '豆制品': '🫘', '奶制品': '🥛', '坚果': '🥜', '调味品': '🧂', '其他': '🍽️',
  };

  // ----------- 分类列表（支持搜索过滤） -----------
  const allCategories = useMemo(() => {
    const cats = ['全部', ...new Set(pageIngredients.map((i) => i.category || '其他'))];
    return cats;
  }, [pageIngredients]);

  // ----------- 过滤后的食材 -----------
  const filteredIngredients = useMemo(() => {
    return pageIngredients.filter((ing) => {
      const matchCat = activeCategory === '全部' || ing.category === activeCategory;
      const matchSearch = !searchQuery || (ing.name || '').includes(searchQuery);
      return matchCat && matchSearch;
    });
  }, [pageIngredients, activeCategory, searchQuery]);

  // ----------- 按分类分组展示 -----------
  const grouped = useMemo(() => {
    if (activeCategory !== '全部') {
      return { [activeCategory]: filteredIngredients };
    }
    return filteredIngredients.reduce((acc, ing) => {
      const cat = ing.category || '其他';
      if (!acc[cat]) acc[cat] = [];
      acc[cat].push(ing);
      return acc;
    }, {});
  }, [filteredIngredients, activeCategory]);

  // ----------- GI 标签颜色 -----------
  const giTag = (gi) => {
    if (gi <= 55) return { label: '低GI', cls: 'bg-emerald-100 text-emerald-700' };
    if (gi <= 70) return { label: '中GI', cls: 'bg-amber-100 text-amber-700' };
    return { label: '高GI', cls: 'bg-red-100 text-red-600' };
  };

  // 餐次选项
  const mealTypes = [
    { id: 'breakfast', label: '早餐', icon: '🌅', time: '06:00-10:00', bg: 'bg-amber-50', border: 'border-amber-200' },
    { id: 'lunch', label: '午餐', icon: '☀️', time: '11:00-14:00', bg: 'bg-orange-50', border: 'border-orange-200' },
    { id: 'afternoonTea', label: '下午茶', icon: '🍵', time: '14:00-17:00', bg: 'bg-purple-50', border: 'border-purple-200' },
    { id: 'dinner', label: '晚餐', icon: '🌙', time: '17:00-21:00', bg: 'bg-blue-50', border: 'border-blue-200' },
  ];

  // ============================================================
  // RENDER
  // ============================================================
  return (
    <div className="px-3 py-2">
      {/* 顶部 Header */}
      <div className="bg-white rounded-2xl p-4 mb-2 border border-gray-100">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-gray-900 font-bold text-lg">🥄 食材搭配</h1>
            <p className="text-gray-400 text-xs mt-0.5">选择食材，智能推荐菜谱</p>
          </div>
          {currentStep > 1 && (
            <button
              onClick={handleReset}
              className="bg-gray-100 hover:bg-gray-200 text-gray-500 text-xs px-3 py-1.5 rounded-full flex items-center gap-1 transition-all"
            >
              <RefreshCw size={12} />
              重新选择
            </button>
          )}
        </div>
      </div>

      {/* 步骤条 */}
      <StepIndicator currentStep={currentStep} />

      {/* ========================================================= */}
      {/* 步骤1：选择食材 */}
      {/* ========================================================= */}
      {currentStep === 1 && (
        <div className="space-y-3">
          {/* 已选食材 Tags */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
            <div className="px-4 py-3 border-b border-gray-100 flex items-center justify-between">
              <h2 className="font-semibold text-gray-800 text-sm">
                已选食材
                {selectedIngredients.length > 0 && (
                  <span className="ml-1 text-emerald-500 font-bold">{selectedIngredients.length}</span>
                )}
              </h2>
              {selectedIngredients.length > 0 && (
                <button
                  onClick={clearIngredients}
                  className="text-xs text-gray-400 hover:text-red-400 transition-colors"
                >
                  清空全部
                </button>
              )}
            </div>
            {selectedIngredients.length > 0 ? (
              <div className="px-4 py-3 flex flex-wrap gap-2">
                {selectedIngredients.map((ing) => (
                  <span
                    key={ing.id || ing.name}
                    className="bg-emerald-50 text-emerald-600 text-xs px-3 py-1.5 rounded-full font-medium flex items-center gap-1"
                  >
                    {categoryIcons[ing.category] || '🍽️'} {ing.name}
                    <button
                      onClick={() => toggleIngredient(ing)}
                      className="ml-1 hover:text-emerald-800 font-bold"
                    >
                      ×
                    </button>
                  </span>
                ))}
              </div>
            ) : (
              <div className="px-4 py-5 text-center text-gray-400 text-xs">
                从下方列表点击食材开始添加
              </div>
            )}
          </div>

          {/* 搜索框 */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 px-4 py-3">
            <div className="flex items-center gap-2 bg-gray-50 rounded-xl px-3 py-2">
              <Search size={16} className="text-gray-400 flex-shrink-0" />
              <input
                type="text"
                placeholder="搜索食材..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="flex-1 bg-transparent text-sm text-gray-700 outline-none placeholder:text-gray-400"
              />
              {searchQuery && (
                <button onClick={() => setSearchQuery('')} className="text-gray-400 hover:text-gray-600">
                  <X size={14} />
                </button>
              )}
            </div>
          </div>

          {/* 分类标签 */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 px-4 py-3">
            <div className="flex items-center gap-2 overflow-x-auto scrollbar-hide pb-1">
              {allCategories.map((cat) => (
                <button
                  key={cat}
                  onClick={() => setActiveCategory(cat)}
                  className={`flex-shrink-0 px-3 py-1.5 rounded-full text-xs font-medium transition-all duration-200 ${
                    activeCategory === cat
                      ? 'bg-emerald-500 text-white shadow-sm'
                      : 'bg-gray-100 text-gray-500 hover:bg-emerald-50 hover:text-emerald-600'
                  }`}
                >
                  {cat === '全部' ? '🏷️ 全部' : `${categoryIcons[cat] || '🍽️'} ${cat}`}
                </button>
              ))}
            </div>
          </div>

          {/* 食材列表（按分类折叠） */}
          {activeCategory === '全部' ? (
            /* 按分类折叠展示 */
            <div className="space-y-2">
              {Object.entries(grouped).map(([cat, items]) => (
                <div key={cat} className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
                  <div className="px-4 py-3 border-b border-gray-50 flex items-center gap-2">
                    <span className="text-lg">{categoryIcons[cat] || '🍽️'}</span>
                    <span className="font-semibold text-gray-800 text-sm">{cat}</span>
                    <span className="text-xs text-gray-400 ml-auto">{items.length}种</span>
                  </div>
                  <div className="px-4 py-3 flex flex-wrap gap-2">
                    {items.map((ing) => {
                      const sel = selectedIngredients.some((s) => s.id === ing.id);
                      return (
                        <button
                          key={ing.id}
                          onClick={() => toggleIngredient(ing)}
                          className={`px-3 py-1.5 rounded-full text-xs font-medium transition-all duration-200 flex items-center gap-1 ${
                            sel
                              ? 'bg-emerald-500 text-white shadow-sm'
                              : 'bg-gray-100 text-gray-600 hover:bg-emerald-50 hover:text-emerald-600'
                          }`}
                        >
                          {sel && <Check size={11} />}
                          {ing.name}
                        </button>
                      );
                    })}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            /* 单一分类平铺展示 */
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
              <div className="flex flex-wrap gap-2">
                {filteredIngredients.map((ing) => {
                  const sel = selectedIngredients.some((s) => s.id === ing.id);
                  return (
                    <button
                      key={ing.id}
                      onClick={() => toggleIngredient(ing)}
                      className={`px-3 py-1.5 rounded-full text-xs font-medium transition-all duration-200 flex items-center gap-1 ${
                        sel
                          ? 'bg-emerald-500 text-white shadow-sm'
                          : 'bg-gray-100 text-gray-600 hover:bg-emerald-50 hover:text-emerald-600'
                      }`}
                    >
                      {sel && <Check size={11} />}
                      {ing.name}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {/* 提交按钮 */}
          <div className="sticky bottom-20 bg-gradient-to-t from-gray-50 via-gray-50 to-transparent pt-4 pb-2">
            <button
              onClick={handleSubmitIngredients}
              disabled={selectedIngredients.length === 0}
              className={`w-full py-3.5 rounded-2xl font-semibold text-sm transition-all duration-200 flex items-center justify-center gap-2 ${
                selectedIngredients.length > 0
                  ? 'bg-emerald-500 text-white shadow-lg shadow-emerald-200 active:scale-95'
                  : 'bg-gray-200 text-gray-400 cursor-not-allowed'
              }`}
            >
              <SlidersHorizontal size={16} />
              {selectedIngredients.length > 0
                ? `提交食材 · 生成推荐方案 (${selectedIngredients.length}种)`
                : '请选择食材'}
            </button>
          </div>
        </div>
      )}

      {/* ========================================================= */}
      {/* 步骤2：选择餐次 */}
      {/* ========================================================= */}
      {currentStep === 2 && (
        <div className="space-y-4">
          {/* 已选食材摘要 */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
            <div className="flex items-center gap-2 mb-2">
              <Leaf size={16} className="text-emerald-500" />
              <h2 className="font-semibold text-gray-800 text-sm">已选食材</h2>
              <span className="ml-auto text-xs text-emerald-500 font-bold">{selectedIngredients.length}种</span>
            </div>
            <div className="flex flex-wrap gap-1.5">
              {selectedIngredients.map((ing) => (
                <span key={ing.id} className="text-xs bg-emerald-50 text-emerald-600 px-2 py-0.5 rounded-full">
                  {ing.name}
                </span>
              ))}
            </div>
          </div>

          {/* 分餐规划 */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
            <div className="flex items-center gap-2 mb-3">
              <SlidersHorizontal size={16} className="text-emerald-500" />
              <h2 className="font-semibold text-gray-800 text-sm">分餐规划</h2>
              <span className="ml-auto text-xs text-gray-400">选择目标餐次</span>
            </div>
            <div className="grid grid-cols-2 gap-2">
              {mealTypes.map((meal) => (
                <button
                  key={meal.id}
                  onClick={() => handleSelectMealTime(meal.id)}
                  className={`${meal.bg} border ${meal.border} rounded-xl p-4 text-left transition-all duration-200 active:scale-95 shadow-sm`}
                >
                  <div className="text-2xl mb-1">{meal.icon}</div>
                  <div className="text-gray-800 font-bold text-sm">{meal.label}</div>
                  <div className="text-gray-400 text-xs mt-0.5">{meal.time}</div>
                  {records[getBeijingDate()]?.[meal.id]?.length > 0 && (
                    <div className="mt-1 text-[10px] text-emerald-600 font-medium">
                      已安排 {records[getBeijingDate()][meal.id].length} 道
                    </div>
                  )}
                </button>
              ))}
            </div>
          </div>

          {/* 返回上一步 */}
          <button
            onClick={() => setCurrentStep(1)}
            className="w-full py-2.5 text-sm text-gray-400 hover:text-gray-600 text-center transition-colors"
          >
            ← 返回上一步
          </button>
        </div>
      )}

      {/* ========================================================= */}
      {/* 步骤3：推荐食材（真实 API 数据） */}
      {/* ========================================================= */}
      {currentStep === 3 && (
        <div>
          {/* Loading 态 */}
          {isLoading && (
            <div className="flex flex-col items-center justify-center py-20 text-gray-400">
              <Loader2 size={40} className="animate-spin mb-4 text-emerald-400" />
              <p className="text-sm font-medium text-gray-500 mb-1">正在搜索菜谱...</p>
              <p className="text-xs text-gray-400">
                关键词：{(selectedIngredients || []).map((i) => i?.name || '').join(' + ')}
              </p>
            </div>
          )}

          {/* 错误态 */}
          {!isLoading && fetchError && (
            <div className="text-center py-20">
              <div className="text-4xl mb-3">⚠️</div>
              <p className="text-sm text-gray-500 mb-1">{fetchError}</p>
              <div className="flex gap-2 justify-center mt-4">
                <button
                  onClick={loadRecipesFromAPI}
                  className="px-4 py-2 bg-emerald-500 text-white text-xs rounded-full font-medium"
                >
                  重试
                </button>
                <button
                  onClick={() => setCurrentStep(2)}
                  className="px-4 py-2 bg-gray-100 text-gray-500 text-xs rounded-full font-medium"
                >
                  重新选择
                </button>
              </div>
            </div>
          )}

          {/* 空结果 */}
          {!isLoading && !fetchError && apiRecipes.length === 0 && (
            <div className="text-center py-20 text-gray-400">
              <div className="text-4xl mb-3">🔍</div>
              <p className="text-sm">未找到相关菜谱</p>
              <button onClick={loadRecipesFromAPI} className="mt-3 text-emerald-500 text-xs hover:underline">
                重新搜索
              </button>
            </div>
          )}

          {/* 食谱列表 */}
          {!isLoading && !fetchError && apiRecipes.length > 0 && (
            <div>
              <div className="flex items-center justify-between mb-3 px-1">
                <div>
                  <h2 className="text-sm font-semibold text-gray-800">
                    为您找到 {apiRecipes.length} 道菜谱
                  </h2>
                  <p className="text-xs text-gray-400 mt-0.5">
                    基于：{(selectedIngredients || []).map((i) => i?.name || '').join(' + ')}
                    {selectedMealTime && (
                      <span className="ml-1 text-emerald-500">
                        → {mealTypes.find((m) => m.id === selectedMealTime)?.label}
                      </span>
                    )}
                  </p>
                </div>
                <button
                  onClick={loadRecipesFromAPI}
                  className="text-xs text-emerald-500 flex items-center gap-1 hover:text-emerald-700"
                >
                  <RefreshCw size={12} />
                  换一批
                </button>
              </div>

              {/* 极简纯文本列表 */}
              <div className="space-y-2.5 pb-6">
                {apiRecipes.map((recipe, idx) => {
                  const gi = recipe.gi || 45;
                  const { label, cls } = giTag(gi);
                  const recipeName = getRecipeName(recipe);
                  const recipeId = getRecipeId(recipe);
                  const isAdding = addingToMeal === recipeId;
                  const mealLabel = { breakfast: '早餐', lunch: '午餐', afternoonTea: '下午茶', dinner: '晚餐' }[selectedMealTime] || '添加';
                  const alreadyAdded = records[getBeijingDate()]?.[selectedMealTime]?.some(
                    (r) => getRecipeId(r) === recipeId
                  );

                  return (
                    <div
                      key={recipeId + idx}
                      className="bg-white rounded-xl border border-gray-100 shadow-sm px-4 py-3.5 hover:shadow-md hover:border-emerald-100 transition-all duration-200 cursor-pointer active:bg-emerald-50/30"
                      onClick={() => handleOpenDetail(recipe)}
                    >
                      {/* 顶部：菜名 + GI 徽章 */}
                      <div className="flex items-start justify-between gap-3 mb-2.5">
                        <h3 className="text-base font-bold text-gray-800 leading-tight tracking-wide flex-1 min-w-0">
                          {recipeName}
                        </h3>
                        <span className={`flex-shrink-0 text-[11px] px-2.5 py-1 rounded-full font-semibold ${cls}`}>
                          GI {gi} {label}
                        </span>
                      </div>

                      {/* 中部：营养数据横向平铺 */}
                      <div className="flex items-center gap-3 mb-3 flex-wrap">
                        {recipe.calories != null && (
                          <span className="text-sm text-gray-500 flex items-center gap-1">
                            <span>🔥</span>
                            <span className="font-medium">{recipe.calories}</span>
                            <span className="text-gray-400">kcal</span>
                          </span>
                        )}
                        {recipe.carbs != null && (
                          <span className="text-sm text-gray-500 flex items-center gap-1">
                            <span>🌾</span>
                            <span className="font-medium">{recipe.carbs}</span>
                            <span className="text-gray-400">g碳水</span>
                          </span>
                        )}
                        {recipe.protein != null && (
                          <span className="text-sm text-gray-500 flex items-center gap-1">
                            <span>🥩</span>
                            <span className="font-medium">{recipe.protein}</span>
                            <span className="text-gray-400">g蛋白</span>
                          </span>
                        )}
                        {recipe.fat != null && (
                          <span className="text-sm text-gray-500 flex items-center gap-1">
                            <span>🧈</span>
                            <span className="font-medium">{recipe.fat}</span>
                            <span className="text-gray-400">g脂肪</span>
                          </span>
                        )}
                        {recipe.peopleNum && (
                          <span className="text-sm text-gray-400 flex items-center gap-1">
                            <span>👤</span>
                            {recipe.peopleNum}人份
                          </span>
                        )}
                      </div>

                      {/* 用料摘要（弱化展示）- 支持天行API的yuanliao字段 */}
                      {(recipe.ingredients || recipe.yuanliao) && (
                        <p className="text-xs text-gray-400 mb-3 leading-relaxed line-clamp-1">
                          {recipe.yuanliao || (Array.isArray(recipe.ingredients) 
                            ? recipe.ingredients.join(' · ') 
                            : recipe.ingredients.replace(/\|/g, ' · '))}
                        </p>
                      )}

                      {/* 底部：操作按钮 */}
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-xs text-gray-400">点击查看详情</span>
                        <button
                          onClick={(e) => { e.stopPropagation(); handleAddToMeal(recipe); }}
                          disabled={isAdding}
                          className={`px-4 py-1.5 rounded-lg text-sm font-medium transition-all duration-200 active:scale-95 flex-shrink-0 ${
                            alreadyAdded
                              ? 'bg-emerald-50 text-emerald-500 cursor-default'
                              : isAdding
                              ? 'bg-emerald-400 text-white'
                              : 'bg-emerald-500 text-white hover:bg-emerald-600 shadow-sm'
                          }`}
                        >
                          {alreadyAdded ? '✓ 已添加' : isAdding ? '添加中...' : `+ ${mealLabel}`}
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>

              {/* 返回重选 */}
              <div className="text-center pb-4">
                <button
                  onClick={() => setCurrentStep(2)}
                  className="text-xs text-gray-400 hover:text-gray-600 transition-colors"
                >
                  ← 重新选择餐次
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* 全局复用：菜谱详情弹窗 */}
      {activeRecipe && (
        <RecipeDetailModal
          recipe={activeRecipe}
          onClose={() => setActiveRecipe(null)}
        />
      )}
    </div>
  );
}
