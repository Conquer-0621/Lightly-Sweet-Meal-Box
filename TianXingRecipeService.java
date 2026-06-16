import React, { useEffect, useState } from 'react';
import { X, Flame, Wheat, Beef, Sun, Clock, Tag, Lightbulb, ChefHat, ListChecks, Plus, Heart } from 'lucide-react';
import useMealStore from '../store/useMealStore';

// ============================================================
// 调试工具函数：打印接收到的完整数据
// ============================================================
function debugLog(recipe) {
  console.group('🍽️ RecipeDetailModal 收到的菜谱数据');
  console.log('完整对象:', recipe);
  console.log('ID (_id/id):', recipe?._id, recipe?.id);
  console.log('菜名 (name/title/cp_name):', recipe?.name, recipe?.title, recipe?.cp_name);
  console.log('图片 (image/pic/cover):', recipe?.image, recipe?.pic, recipe?.cover);
  console.log('做法 (steps/instructions/directions/zuofa):', recipe?.steps, recipe?.instructions, recipe?.directions, recipe?.zuofa);
  console.log('原料 (ingredients/materials/yuanliao):', recipe?.ingredients, recipe?.materials, recipe?.yuanliao);
  console.log('调料 (seasoning/tiaoliao):', recipe?.seasoning, recipe?.tiaoliao);
  console.log('小贴士 (tip/tips/tishi):', recipe?.tip, recipe?.tips, recipe?.tishi);
  console.log('类型 (type_name/category/type):', recipe?.type_name, recipe?.category, recipe?.type);
  console.log('营养 (calories/nutrition):', recipe?.calories, recipe?.nutrition);
  console.log('GI (gi):', recipe?.gi);
  console.groupEnd();
}

// ============================================================
// 工具函数：解析做法字符串 → 有序步骤数组
// 天行API返回: "1.洗菜...2.切块...3.下锅..." (单行连写)
// ============================================================
export function parseSteps(zuofa) {
  if (!zuofa || typeof zuofa !== 'string') return [];
  // 优先按 "数字." 拆（如 "1. xxx"）
  const parts = zuofa.split(/(?=\d+\.)/);
  const steps = parts
    .map((s) => s.trim())
    .filter((s) => s.length > 0)
    // 去掉前导数字标号，纯化文本
    .map((s) => s.replace(/^\d+[.)：:\s]+/, '').trim())
    .filter((s) => s.length > 0);
  return steps.length > 0 ? steps : [zuofa.trim()];
}

// ============================================================
// 工具函数：解析原料/调料字符串 → 列表项数组
// 支持 ";", "；", "\n", "|" 分隔
// ============================================================
export function parseIngredients(raw) {
  if (!raw || typeof raw !== 'string') return [];
  return raw
    .split(/[;；\n|]/)
    .map((s) => s.trim())
    .filter((s) => s.length > 0);
}

// ============================================================
// 工具函数：提取菜谱ID（兼容多种字段名）
// ============================================================
export function getRecipeId(recipe) {
  return recipe?._id || recipe?.id || null;
}

// ============================================================
// 工具函数：提取菜名（兼容多个可能字段）
// ============================================================
export function getRecipeName(recipe) {
  return recipe?.name || recipe?.cp_name || recipe?.title || recipe?.title || '未知菜名';
}

// ============================================================
// 工具函数：提取图片URL
// ============================================================
export function getRecipeImage(recipe) {
  return (
    recipe?.image ||
    recipe?.pic ||
    recipe?.cover ||
    ''
  );
}

// ============================================================
// 工具函数：提取做法数据（支持多种字段名）
// ============================================================
export function getRecipeSteps(recipe) {
  // 后端英文体系: steps, instructions, directions
  // 天行API中文体系: zuofa
  const rawSteps = recipe?.steps || recipe?.instructions || recipe?.directions || recipe?.zuofa;
  if (!rawSteps) return [];
  
  // 如果是字符串（从天行API来的连写格式），进行解析
  if (typeof rawSteps === 'string') {
    return parseSteps(rawSteps);
  }
  
  // 如果是数组，直接返回（支持直接传入 steps 数组的情况）
  if (Array.isArray(rawSteps)) {
    return rawSteps.map(step => {
      if (typeof step === 'string') return step;
      if (typeof step === 'object') {
        return step.text || step.content || step.description || JSON.stringify(step);
      }
      return String(step);
    }).filter(Boolean);
  }
  
  return [];
}

// ============================================================
// 工具函数：提取原料数据（支持多种字段名）
// ============================================================
export function getRecipeIngredients(recipe) {
  // 后端英文体系: ingredients, materials
  // 天行API中文体系: yuanliao
  const rawIngredients = recipe?.ingredients || recipe?.materials || recipe?.yuanliao;
  if (!rawIngredients) return { main: [], seasoning: [] };
  
  // 如果是字符串，解析
  if (typeof rawIngredients === 'string') {
    const parsed = parseIngredients(rawIngredients);
    return { main: parsed, seasoning: [] };
  }
  
  // 如果是数组，假设全为主料
  if (Array.isArray(rawIngredients)) {
    return { 
      main: rawIngredients.map(item => typeof item === 'string' ? item : item.name || item.ingredient || JSON.stringify(item)),
      seasoning: [] 
    };
  }
  
  // 如果是对象 { main: [], seasoning: [] } 格式
  if (typeof rawIngredients === 'object') {
    return {
      main: Array.isArray(rawIngredients.main) ? rawIngredients.main : [],
      seasoning: Array.isArray(rawIngredients.seasoning) ? rawIngredients.seasoning : []
    };
  }
  
  return { main: [], seasoning: [] };
}

// ============================================================
// 工具函数：提取营养数据（支持多种字段名和嵌套结构）
// ============================================================
export function getRecipeNutrition(recipe) {
  // 直接字段
  if (recipe?.calories != null) {
    return {
      calories: recipe.calories,
      carbs: recipe.carbs,
      protein: recipe.protein,
      fat: recipe.fat,
      fiber: recipe.fiber
    };
  }
  
  // 嵌套在 nutrition 对象中
  if (recipe?.nutrition) {
    const n = recipe.nutrition;
    return {
      calories: n.calories,
      carbs: n.carbs,
      protein: n.protein,
      fat: n.fat,
      fiber: n.fiber
    };
  }
  
  return null;
}

// ============================================================
// 工具函数：提取类型标签
// ============================================================
export function getRecipeType(recipe) {
  return recipe?.type_name || recipe?.category || recipe?.type || recipe?.tag || '';
}

// ============================================================
// 工具函数：提取小贴士
// ============================================================
export function getRecipeTip(recipe) {
  return recipe?.tishi || recipe?.tip || recipe?.tips || recipe?.note || recipe?.notes || '';
}

// ============================================================
// 工具函数：获取GI标签样式
// ============================================================
function getGILabel(gi) {
  const v = Number(gi);
  if (v <= 55) return { label: '低GI', cls: 'bg-emerald-100 text-emerald-700', dot: 'bg-emerald-500' };
  if (v <= 70) return { label: '中GI', cls: 'bg-amber-100 text-amber-700', dot: 'bg-amber-500' };
  return { label: '高GI', cls: 'bg-red-100 text-red-600', dot: 'bg-red-500' };
}

// ============================================================
// 默认占位图（精美的渐变背景 + 食物emoji）
// ============================================================
const DEFAULT_PLACEHOLDER = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2YzOGZmMiIvPjxjaXJjbGUgY3g9IjUwIiBjeT0iNDUiIHI9IjE4IiBmaWxsPSIjZmZmIj94PSIxMCIgeT0iMTAiPjwvY2lyY2xlPjx0ZXh0IHg9IjUwIiB5PSI1NSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1zaXplPSIyNCIgZmlsbD0iI2ZmZiI+1YjQvtGPPC90ZXh0Pjwvc3ZnPg==';

// ============================================================
// 组件：菜谱详情弹窗 - 瑞幸/喜茶沉浸式风格
// ============================================================
export default function RecipeDetailModal({ recipe, onClose }) {
  const [visible, setVisible] = useState(false);
  const [imageError, setImageError] = useState(false);

  // 获取收藏相关状态和方法
  const { toggleFavorite, isFavorite, favoriteRecipes, showToast } = useMealStore();
  
  // 使用 recipeId 获取收藏状态，确保实时更新
  const recipeId = recipe ? getRecipeId(recipe) : null;
  const favorited = recipeId ? favoriteRecipes.some(r => (r._id || r.id) === recipeId) : false;

  // 入场动画
  useEffect(() => {
    const t = setTimeout(() => setVisible(true), 20);
    return () => clearTimeout(t);
  }, []);

  // 切换收藏（使用 ref 存储当前状态避免闭包问题）
  const handleToggleFavorite = (e) => {
    e && e.stopPropagation && e.stopPropagation();
    if (!recipe) return;
    
    // 再次检查当前状态（避免快速点击时的闭包问题）
    const currentRecipeId = getRecipeId(recipe);
    const currentFavorited = currentRecipeId ? favoriteRecipes.some(r => (r._id || r.id) === currentRecipeId) : false;
    
    toggleFavorite(recipe);
    // 注意：toast 提示由 Store 内部处理，避免状态不一致
  };

  // 调试：打印接收到的数据
  useEffect(() => {
    debugLog(recipe);
  }, [recipe]);

  if (!recipe) return null;

  const name = getRecipeName(recipe);
  const image = getRecipeImage(recipe);
  const gi = Number(recipe.gi) || 45;
  const { label: giLabel, cls: giCls, dot: giDot } = getGILabel(gi);

  // 核心数据读取（兼容中英文两种后端字段体系）
  const steps = getRecipeSteps(recipe);
  const { main: mainIngredients, seasoning: seasonings } = getRecipeIngredients(recipe);
  const tip = getRecipeTip(recipe);
  const typeName = getRecipeType(recipe);
  const nutrition = getRecipeNutrition(recipe);

  // 合并所有食材用于展示
  const allIngredients = [...mainIngredients, ...seasonings].filter(Boolean);

  // 关闭时先动画退出
  const handleClose = () => {
    setVisible(false);
    setTimeout(onClose, 300);
  };

  const hasDetail = steps.length > 0 || mainIngredients.length > 0 || seasonings.length > 0 || tip;

  return (
    <>
      {/* 遮罩 - 强制提升到 TabBar 之上 */}
      <div
        className={`fixed inset-0 bg-black/50 backdrop-blur-sm z-[9999] transition-opacity duration-300 ${
          visible ? 'opacity-100' : 'opacity-0'
        }`}
        onClick={handleClose}
      />

      {/* 沉浸式弹窗容器 */}
      <div
        className={`fixed inset-x-0 bottom-0 z-[10000] bg-white rounded-t-[28px] shadow-2xl transition-transform duration-300 ease-out ${
          visible ? 'translate-y-0' : 'translate-y-full'
        }`}
        style={{
          height: '92vh',
          maxWidth: '480px',
          margin: '0 auto',
          overflow: 'hidden',
          display: 'flex',
          flexDirection: 'column',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* ============================================================ */}
        {/* 沉浸式头图区域 (Hero Image) */}
        {/* ============================================================ */}
        <div className="relative flex-shrink-0" style={{ height: '260px' }}>
          {/* 背景图 */}
          <div
            className="absolute inset-0 bg-cover bg-center"
            style={{
              backgroundImage: image && !imageError ? `url(${image})` : `url(${DEFAULT_PLACEHOLDER})`,
              backgroundColor: imageError ? '#f3eff7' : undefined,
            }}
          />
          
          {/* 渐变遮罩 */}
          <div className="absolute inset-0 bg-gradient-to-b from-black/40 via-black/10 to-transparent" />

          {/* 顶部按钮组 */}
          <div className="absolute top-4 right-4 flex gap-2">
            {/* 收藏按钮 */}
            <button
              onClick={handleToggleFavorite}
              className={`w-9 h-9 rounded-full backdrop-blur-md flex items-center justify-center transition-all active:scale-95 shadow-lg ${
                favorited
                  ? 'bg-red-500 text-white'
                  : 'bg-black/30 text-white hover:bg-black/50'
              }`}
            >
              <Heart size={18} className={favorited ? 'fill-current' : ''} />
            </button>
            {/* 关闭按钮 */}
            <button
              onClick={handleClose}
              className="w-9 h-9 rounded-full bg-black/30 backdrop-blur-md text-white flex items-center justify-center hover:bg-black/50 transition-all active:scale-95 shadow-lg"
            >
              <X size={18} />
            </button>
          </div>

          {/* 顶部拖拽指示条 */}
          <div className="absolute top-2 left-1/2 -translate-x-1/2 w-10 h-1 bg-white/40 rounded-full" />

          {/* 类型标签 */}
          {typeName && (
            <div className="absolute top-4 left-4">
              <span className="px-3 py-1.5 rounded-full bg-white/90 backdrop-blur-md text-xs font-semibold text-gray-700 shadow-sm">
                {typeName}
              </span>
            </div>
          )}

          {/* 底部渐变 */}
          <div className="absolute bottom-0 left-0 right-0 h-24 bg-gradient-to-t from-white to-transparent" />
        </div>

        {/* ============================================================ */}
        {/* 悬浮信息卡片 (Floating Title Card) */}
        {/* ============================================================ */}
        <div className="relative flex-shrink-0 px-5 -mt-10 z-10">
          <div className="bg-white rounded-2xl shadow-xl p-4 border border-gray-50">
            {/* 标题行 */}
            <div className="flex items-start gap-3 mb-3">
              <div className="flex-1 min-w-0">
                <h2 className="text-xl font-bold text-gray-900 leading-tight mb-1">{name}</h2>
                {/* 标签行 */}
                <div className="flex items-center gap-2 flex-wrap">
                  <span className={`inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full font-semibold ${giCls}`}>
                    <span className={`w-1.5 h-1.5 rounded-full ${giDot}`} />
                    GI {gi} · {giLabel}
                  </span>
                </div>
              </div>
            </div>

            {/* 营养指标横条 */}
            <div className="grid grid-cols-4 gap-2">
              {nutrition?.calories != null && (
                <div className="bg-orange-50 rounded-xl p-2.5 text-center">
                  <Flame size={16} className="text-orange-500 mx-auto mb-1" />
                  <div className="text-sm font-bold text-gray-800">{nutrition.calories}</div>
                  <div className="text-[10px] text-gray-400">千卡</div>
                </div>
              )}
              {nutrition?.carbs != null && (
                <div className="bg-amber-50 rounded-xl p-2.5 text-center">
                  <Wheat size={16} className="text-amber-500 mx-auto mb-1" />
                  <div className="text-sm font-bold text-gray-800">{nutrition.carbs}g</div>
                  <div className="text-[10px] text-gray-400">碳水</div>
                </div>
              )}
              {nutrition?.protein != null && (
                <div className="bg-rose-50 rounded-xl p-2.5 text-center">
                  <Beef size={16} className="text-rose-500 mx-auto mb-1" />
                  <div className="text-sm font-bold text-gray-800">{nutrition.protein}g</div>
                  <div className="text-[10px] text-gray-400">蛋白质</div>
                </div>
              )}
              {nutrition?.fat != null && (
                <div className="bg-yellow-50 rounded-xl p-2.5 text-center">
                  <Sun size={16} className="text-yellow-500 mx-auto mb-1" />
                  <div className="text-sm font-bold text-gray-800">{nutrition.fat}g</div>
                  <div className="text-[10px] text-gray-400">脂肪</div>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* ============================================================ */}
        {/* 可滚动内容区 */}
        {/* ============================================================ */}
        <div 
          className="flex-1 overflow-y-auto px-5 py-4 space-y-4"
          style={{ 
            paddingBottom: '80px', // 为底部操作栏留空间
            WebkitOverflowScrolling: 'touch',
          }}
        >
          {/* ============================================================ */}
          {/* 模块 A：用料清单 (Ingredients) */}
          {/* ============================================================ */}
          {allIngredients.length > 0 && (
            <section className="bg-gradient-to-br from-emerald-50 to-teal-50 rounded-2xl p-4 border border-emerald-100/50">
              <div className="flex items-center gap-2 mb-3">
                <div className="w-8 h-8 bg-emerald-500 rounded-xl flex items-center justify-center shadow-sm">
                  <ListChecks size={16} className="text-white" />
                </div>
                <h3 className="font-bold text-gray-800 text-base">👩‍🍳 用料清单</h3>
                <span className="ml-auto text-xs text-emerald-600 font-medium bg-emerald-100 px-2 py-0.5 rounded-full">
                  {allIngredients.length}项
                </span>
              </div>

              {/* 原料 */}
              {mainIngredients.length > 0 && (
                <div className="mb-3">
                  <div className="flex items-center gap-1.5 mb-2">
                    <Tag size={12} className="text-emerald-600" />
                    <span className="text-xs font-semibold text-emerald-700">主料</span>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {mainIngredients.map((item, idx) => (
                      <span
                        key={idx}
                        className="px-3 py-1.5 bg-white rounded-full text-sm text-gray-700 shadow-sm border border-emerald-100"
                      >
                        {item}
                      </span>
                    ))}
                  </div>
                </div>
              )}

              {/* 调料 */}
              {seasonings.length > 0 && (
                <div>
                  <div className="flex items-center gap-1.5 mb-2">
                    <span className="text-sm">🧂</span>
                    <span className="text-xs font-semibold text-amber-700">调料</span>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {seasonings.map((item, idx) => (
                      <span
                        key={idx}
                        className="px-3 py-1.5 bg-amber-50 rounded-full text-sm text-amber-700 shadow-sm border border-amber-100"
                      >
                        {item}
                      </span>
                    ))}
                  </div>
                </div>
              )}
            </section>
          )}

          {/* ============================================================ */}
          {/* 模块 B：烹饪步骤 (Steps) */}
          {/* ============================================================ */}
          {steps.length > 0 && (
            <section className="bg-gradient-to-br from-blue-50 to-indigo-50 rounded-2xl p-4 border border-blue-100/50">
              <div className="flex items-center gap-2 mb-3">
                <div className="w-8 h-8 bg-blue-500 rounded-xl flex items-center justify-center shadow-sm">
                  <ChefHat size={16} className="text-white" />
                </div>
                <h3 className="font-bold text-gray-800 text-base">🥘 烹饪步骤</h3>
                <span className="ml-auto text-xs text-blue-600 font-medium bg-blue-100 px-2 py-0.5 rounded-full">
                  {steps.length}步
                </span>
              </div>

              <div className="space-y-4">
                {steps.map((step, idx) => (
                  <div key={idx} className="flex gap-3">
                    {/* 圆形数字标号 */}
                    <div className="flex-shrink-0 w-8 h-8 rounded-full bg-blue-500 text-white text-sm font-bold flex items-center justify-center shadow-sm">
                      {idx + 1}
                    </div>
                    <div className="flex-1 pt-1">
                      <p className="text-sm text-gray-700 leading-relaxed">{step}</p>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* ============================================================ */}
          {/* 模块 C：小贴士 (Tips) */}
          {/* ============================================================ */}
          {tip && tip.trim() && (
            <section className="bg-gradient-to-r from-amber-50 to-yellow-50 rounded-2xl p-4 border border-amber-200/50">
              <div className="flex items-center gap-2 mb-2">
                <div className="w-8 h-8 bg-gradient-to-br from-amber-400 to-orange-400 rounded-xl flex items-center justify-center shadow-sm">
                  <Lightbulb size={16} className="text-white" />
                </div>
                <h3 className="font-bold text-gray-800 text-base">💡 小贴士</h3>
              </div>
              <p className="text-sm text-amber-800 leading-relaxed pl-10">{tip.trim()}</p>
            </section>
          )}

          {/* ============================================================ */}
          {/* 空状态 */}
          {/* ============================================================ */}
          {!hasDetail && (
            <div className="flex flex-col items-center justify-center py-12 text-gray-400">
              <div className="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mb-3">
                <span className="text-4xl">🍽️</span>
              </div>
              <p className="text-sm font-medium text-gray-500 mb-1">暂无详细数据</p>
              <p className="text-xs text-gray-400">该菜谱信息尚在补充中</p>
            </div>
          )}

          {/* 底部安全距离 */}
          <div className="h-4" />
        </div>

        {/* ============================================================ */}
        {/* 底部吸底操作栏 (Sticky Bottom Bar) */}
        {/* ============================================================ */}
        <div className="absolute bottom-0 left-0 right-0 bg-white/95 backdrop-blur-md border-t border-gray-100 px-5 py-4 z-20">
          <button
            onClick={handleClose}
            className="w-full py-3.5 rounded-2xl bg-gradient-to-r from-emerald-500 to-teal-500 text-white font-bold text-base shadow-lg shadow-emerald-200/50 active:scale-[0.98] transition-all flex items-center justify-center gap-2"
          >
            <span className="text-lg">✓</span>
            好的，了解了
          </button>
        </div>
      </div>
    </>
  );
}
