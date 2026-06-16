import React, { useState } from 'react';
import { Sparkles, Lightbulb, Clock, Heart, TrendingUp, Users, AlertCircle, MessageCircle } from 'lucide-react';
import useMealStore, { getBeijingDate } from '../../store/useMealStore';
import AIChatModal from '../AIChatModal';
import logoImg from '../../../static/logo.png';

const dailyTips = [
  {
    icon: TrendingUp,
    title: '低GI主食搭配',
    content: '藜麦、荞麦、燕麦等粗粮升糖慢，搭配蔬菜和蛋白质可进一步平稳血糖。',
    color: 'from-green-400 to-emerald-500',
    bgColor: 'bg-green-50',
  },
  {
    icon: Users,
    title: '餐次分配技巧',
    content: '少食多餐有助于血糖平稳，建议每日4-5餐，避免血糖大幅波动。',
    color: 'from-blue-400 to-indigo-500',
    bgColor: 'bg-blue-50',
  },
  {
    icon: Heart,
    title: '健康脂肪摄入',
    content: '牛油果、坚果、三文鱼富含Omega-3，有益心血管健康，适量食用更佳。',
    color: 'from-pink-400 to-rose-500',
    bgColor: 'bg-pink-50',
  },
  {
    icon: AlertCircle,
    title: '注意隐性糖分',
    content: '酱料、调味品中可能含有隐藏糖分，选择食材时建议查看配料表。',
    color: 'from-amber-400 to-orange-500',
    bgColor: 'bg-amber-50',
  },
];

export default function HomePage() {
  const {
    getDayNutrition,
    userGoals,
    records,
    setActiveTab,
    userInfo,
  } = useMealStore();

  // AI 聊天面板状态
  const [isChatOpen, setIsChatOpen] = useState(false);

  // 获取今日营养数据
  const todayDate = getBeijingDate();
  const nutrition = getDayNutrition(todayDate);
  const targets = userGoals;
  // 计算营养百分比
  const percentages = {
    calories: targets.calories > 0 ? Math.round((nutrition.calories / targets.calories) * 100) : 0,
    carbs: targets.carbs > 0 ? Math.round((nutrition.carbs / targets.carbs) * 100) : 0,
    protein: targets.protein > 0 ? Math.round((nutrition.protein / targets.protein) * 100) : 0,
    fat: targets.fat > 0 ? Math.round((nutrition.fat / targets.fat) * 100) : 0,
  };

  // 获取今日数据（使用北京时间）
  const todayData = records[todayDate] || { breakfast: [], lunch: [], afternoonTea: [], dinner: [] };
  const allTodayRecipes = Object.values(todayData).flat();
  const carbsPct = percentages.carbs;

  const displayRecipes = allTodayRecipes.length > 0
    ? allTodayRecipes.slice(0, 4).map((r) => ({
        name: r.title || r.name,
        meal: r.mealType || '已添加',
        gi: r.gi || r.gi_value || 40,
        cal: `${r.calories || 0}kcal`,
        color: 'from-emerald-400 to-teal-500',
        tag: '已在餐次',
        emoji: '🍱',
      }))
    : [
        { name: '三文鱼牛油果藜麦碗', meal: '午餐', gi: 30, cal: '450kcal', color: 'from-emerald-400 to-teal-500', tag: '低GI · 高蛋白', emoji: '🍣' },
        { name: '香菇拌菠菜', meal: '晚餐', gi: 25, cal: '85kcal', color: 'from-green-400 to-emerald-500', tag: '超低GI · 膳食纤维', emoji: '🥬' },
        { name: '蓝莓燕麦粥', meal: '早餐', gi: 45, cal: '190kcal', color: 'from-blue-400 to-indigo-500', tag: '抗氧化 · 润肠', emoji: '🫐' },
        { name: '牛油果虾仁波奇碗', meal: '午餐', gi: 32, cal: '380kcal', color: 'from-lime-400 to-green-500', tag: '优质脂肪 · 低碳水', emoji: '🥑' },
      ];

  return (
    <div className="min-h-screen bg-gray-50 pb-6">
      {/* 顶部 Header - 极简纯白 + AI 助手入口 */}
      <div className="bg-white px-5 pt-10 pb-4 border-b border-gray-100 relative">
        {/* 左下：欢迎信息 */}
        <p className="text-gray-400 text-sm mb-0.5">欢迎回来，{userInfo.name}</p>
        <div className="flex items-center">
          <img src={logoImg} alt="轻糖食匣" className="w-8 h-8 mr-2" />
          <h1 className="text-gray-900 text-2xl font-bold">轻糖食匣</h1>
        </div>
        <p className="text-gray-400 text-xs mt-0.5">科学配餐，健康轻生活</p>

        {/* 右上：AI 助手入口 */}
        <button
          onClick={() => setIsChatOpen(true)}
          className="absolute top-10 right-5 w-11 h-11 rounded-2xl bg-gradient-to-br from-emerald-400 to-teal-500 flex items-center justify-center shadow-lg hover:shadow-xl hover:scale-105 transition-all duration-300 active:scale-95"
          title="AI 控糖营养师"
        >
          <MessageCircle size={22} className="text-white" />
        </button>
      </div>

      {/* AI 聊天面板 */}
      {isChatOpen && <AIChatModal onClose={() => setIsChatOpen(false)} />}

      <div className="px-4 space-y-4">
        {/* 今日营养数据卡片 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4 mt-4">
          <div className="grid grid-cols-3 gap-3">
            {[
              {
                label: '已摄入',
                value: nutrition.calories.toLocaleString(),
                unit: 'kcal',
                sub: `目标 ${targets.calories}`,
                accent: nutrition.calories > targets.calories ? 'text-red-500' : 'text-emerald-600',
                bg: nutrition.calories > targets.calories ? 'bg-red-50' : 'bg-emerald-50',
              },
              {
                label: '碳水控制',
                value: `${carbsPct}%`,
                unit: '目标',
                sub: `${targets.carbs}g碳水`,
                accent: carbsPct > 100 ? 'text-red-500' : 'text-amber-600',
                bg: carbsPct > 100 ? 'bg-red-50' : 'bg-amber-50',
              },
              {
                label: '餐次安排',
                value: allTodayRecipes.length,
                unit: '道菜',
                sub: '已添加',
                accent: 'text-blue-600',
                bg: 'bg-blue-50',
              },
            ].map((item) => (
              <div key={item.label} className={`${item.bg} rounded-2xl p-3 text-center`}>
                <p className={`text-lg font-bold ${item.accent}`}>{item.value}</p>
                <p className="text-gray-400 text-xs mt-0.5">{item.sub}</p>
                <p className="text-gray-500 text-xs mt-0.5">{item.label}</p>
              </div>
            ))}
          </div>
        </div>

        {/* 每日餐次 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
          <div className="flex items-center justify-between mb-4">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-xl bg-emerald-100 flex items-center justify-center">
                <Sparkles size={16} className="text-emerald-600" />
              </div>
              <div>
                <h2 className="text-base font-bold text-gray-800">今日餐次</h2>
                <p className="text-xs text-gray-400">
                  {allTodayRecipes.length > 0 ? `已安排 ${allTodayRecipes.length} 道菜` : '从食材页开始搭配'}
                </p>
              </div>
            </div>
            <button
              onClick={() => setActiveTab('ingredients')}
              className="text-xs text-emerald-600 font-medium bg-emerald-50 px-2.5 py-1 rounded-full hover:bg-emerald-100 transition-colors"
            >
              去添加 →
            </button>
          </div>

          {/* 餐次进度 */}
          <div className="flex gap-2 mb-4">
            {[
              { id: 'breakfast', label: '🌅早餐', count: todayData.breakfast?.length || 0 },
              { id: 'lunch', label: '☀️午餐', count: todayData.lunch?.length || 0 },
              { id: 'afternoonTea', label: '🍵下午茶', count: todayData.afternoonTea?.length || 0 },
              { id: 'dinner', label: '🌙晚餐', count: todayData.dinner?.length || 0 },
            ].map((meal) => (
              <button
                key={meal.id}
                onClick={() => setActiveTab('record')}
                className={`flex-1 py-2 rounded-xl text-xs font-medium transition-all ${
                  meal.count > 0
                    ? 'bg-emerald-100 text-emerald-700'
                    : 'bg-gray-100 text-gray-400'
                }`}
              >
                <div className="text-base mb-0.5">{meal.label.slice(0, 2)}</div>
                <div className="font-bold">{meal.count}道</div>
              </button>
            ))}
          </div>

          {/* 食谱卡片 */}
          <div className="grid grid-cols-2 gap-3">
            {displayRecipes.map((recipe, idx) => (
              <div
                key={idx}
                className="bg-gray-50 rounded-2xl p-3 border border-gray-100 hover:shadow-md transition-all duration-200 cursor-pointer group"
              >
                <div className={`h-20 rounded-xl bg-gradient-to-br ${recipe.color} flex items-center justify-center mb-3 relative overflow-hidden group-hover:scale-105 transition-transform duration-300`}>
                  <span className="text-3xl">{recipe.emoji}</span>
                  <div className="absolute top-2 right-2 bg-white/30 backdrop-blur-sm rounded-full px-1.5 py-0.5 text-xs text-white font-medium">
                    GI {recipe.gi}
                  </div>
                </div>
                <h3 className="text-sm font-semibold text-gray-800 mb-1 leading-snug line-clamp-2">
                  {recipe.name}
                </h3>
                <div className="flex items-center justify-between">
                  <span className="text-xs text-gray-500">{recipe.meal} · {recipe.cal}</span>
                </div>
                <div className="mt-2">
                  <span className="text-xs bg-emerald-50 text-emerald-600 px-2 py-0.5 rounded-full font-medium">
                    {recipe.tag}
                  </span>
                </div>
              </div>
            ))}
          </div>

          <button
            onClick={() => setActiveTab('ingredients')}
            className="w-full mt-4 py-2.5 rounded-xl border-2 border-dashed border-gray-200 text-gray-400 text-sm font-medium hover:border-emerald-300 hover:text-emerald-500 hover:bg-emerald-50 transition-all duration-200"
          >
            前往食材页搭配更多 →
          </button>
        </div>

        {/* 营养小贴士 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
          <div className="flex items-center gap-2 mb-4">
            <div className="w-8 h-8 rounded-xl bg-amber-100 flex items-center justify-center">
              <Lightbulb size={16} className="text-amber-600" />
            </div>
            <div>
              <h2 className="text-base font-bold text-gray-800">营养小贴士</h2>
              <p className="text-xs text-gray-400">健康饮食小知识</p>
            </div>
          </div>

          <div className="space-y-3">
            {dailyTips.map((tip, idx) => {
              const Icon = tip.icon;
              return (
                <div
                  key={idx}
                  className={`${tip.bgColor} rounded-2xl p-4 flex items-start gap-3 hover:shadow-sm transition-shadow duration-200`}
                >
                  <div className={`w-10 h-10 rounded-xl bg-gradient-to-br ${tip.color} flex items-center justify-center flex-shrink-0 shadow-sm`}>
                    <Icon size={18} className="text-white" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <h3 className="text-sm font-bold text-gray-800 mb-0.5">{tip.title}</h3>
                    <p className="text-xs text-gray-500 leading-relaxed">{tip.content}</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* 快捷入口 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
          <h2 className="text-base font-bold text-gray-800 mb-3">快捷功能</h2>
          <div className="grid grid-cols-4 gap-3">
            {[
              { icon: Clock, label: '历史记录', color: 'text-blue-500', bg: 'bg-blue-50', tab: 'record' },
              { icon: Heart, label: '我的收藏', color: 'text-pink-500', bg: 'bg-pink-50', tab: 'profile' },
              { icon: Users, label: '家庭成员', color: 'text-purple-500', bg: 'bg-purple-50', tab: 'profile' },
              { icon: Sparkles, label: 'AI推荐', color: 'text-amber-500', bg: 'bg-amber-50', tab: 'ingredients' },
            ].map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.label}
                  onClick={() => setActiveTab(item.tab)}
                  className="flex flex-col items-center gap-1.5 py-3 rounded-xl hover:bg-gray-50 transition-colors duration-200 active:scale-95"
                >
                  <div className={`w-11 h-11 rounded-full ${item.bg} flex items-center justify-center`}>
                    <Icon size={20} className={item.color} />
                  </div>
                  <span className="text-xs text-gray-600 font-medium">{item.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="h-8" />
      </div>
    </div>
  );
}
