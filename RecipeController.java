import React, { useState } from 'react';
import { TrendingUp, Calendar, Calculator, CheckCircle, Flame, Wheat, Beef, Droplets, Apple, TrendingDown, X } from 'lucide-react';
import useMealStore, { getBeijingDate, getBeijingDateObj } from '../../store/useMealStore';

export default function StatsPage() {
  const {
    getDayNutrition,
    userGoals,
    submitDailyCheckIn,
    hasCheckedInToday,
    showToast,
  } = useMealStore();

  // 打卡成功弹窗状态
  const [showCheckInSuccess, setShowCheckInSuccess] = useState(false);
  const [checkInResult, setCheckInResult] = useState({ days: 28 });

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

  // 获取近7天历史数据（简化版）
  const last7Days = [];
  for (let i = 6; i >= 0; i--) {
    const date = new Date();
    date.setDate(date.getDate() - i);
    const dateStr = getBeijingDate(date);
    last7Days.push({
      date: dateStr,
      nutrition: getDayNutrition(dateStr),
    });
  }

  // 北京时间日期显示
  const todayObj = getBeijingDateObj();
  const todayDisplay = todayObj.toLocaleDateString('zh-CN', {
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  });

  const todayShortDisplay = todayObj.toLocaleDateString('zh-CN', {
    month: 'long',
    day: 'numeric'
  });

  // 环形图数据
  const chartData = [
    { name: '蛋白', value: nutrition.protein, target: targets.protein, percentage: percentages.protein, color: '#ec4899', unit: 'g' },
    { name: '脂肪', value: nutrition.fat, target: targets.fat, percentage: percentages.fat, color: '#f59e0b', unit: 'g' },
    { name: '碳水', value: nutrition.carbs, target: targets.carbs, percentage: percentages.carbs, color: '#10b981', unit: 'g' },
    { name: '纤维', value: nutrition.fiber, target: targets.fiber, percentage: percentages.fiber, color: '#8b5cf6', unit: 'g' },
  ];

  // 营养明细项
  const nutrientItems = [
    { icon: Flame, label: '总热量', value: nutrition.calories, target: targets.calories, unit: 'kcal', color: 'orange', percentage: percentages.calories },
    { icon: Wheat, label: '碳水', value: nutrition.carbs, target: targets.carbs, unit: 'g', color: 'amber', percentage: percentages.carbs },
    { icon: Beef, label: '蛋白', value: nutrition.protein, target: targets.protein, unit: 'g', color: 'pink', percentage: percentages.protein },
    { icon: Droplets, label: '脂肪', value: nutrition.fat, target: targets.fat, unit: 'g', color: 'blue', percentage: percentages.fat },
    { icon: Apple, label: '纤维', value: nutrition.fiber, target: targets.fiber, unit: 'g', color: 'green', percentage: percentages.fiber },
  ];

  const colorClasses = {
    orange: { bg: 'bg-orange-100', text: 'text-orange-500', bar: 'bg-orange-400' },
    amber: { bg: 'bg-amber-100', text: 'text-amber-600', bar: 'bg-amber-400' },
    pink: { bg: 'bg-pink-100', text: 'text-pink-500', bar: 'bg-pink-400' },
    blue: { bg: 'bg-blue-100', text: 'text-blue-500', bar: 'bg-blue-400' },
    green: { bg: 'bg-emerald-100', text: 'text-emerald-600', bar: 'bg-emerald-400' },
  };

  // 判断是否超标
  const isOverBudget = percentages.calories > 100;

  // 安全计算百分比（防止除零）
  const safePercent = (num, total) => {
    if (!total || total === 0) return 0;
    return (num / total) * 100;
  };

  return (
    <div className="min-h-screen bg-gray-50 pb-6">
      {/* 顶部 Header - 极简纯白 */}
      <div className="bg-white px-5 pt-10 pb-4 border-b border-gray-100">
        <h1 className="text-gray-900 text-2xl font-bold">数据看板</h1>
        <p className="text-gray-400 text-xs mt-1">{todayDisplay}</p>
      </div>

      <div className="max-w-md mx-auto px-4 space-y-4">
        {/* 热量总览卡片 - 独立白色卡片 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4 mt-4">
          <div className="flex items-center gap-4">
            <div className="w-14 h-14 rounded-full bg-orange-50 flex items-center justify-center flex-shrink-0">
              <Flame size={28} className="text-orange-500" />
            </div>
            <div className="flex-1">
              <p className="text-gray-400 text-xs">今日总热量</p>
              <p className="text-gray-900 text-2xl font-bold">{nutrition.calories || 0}</p>
              <p className="text-gray-400 text-xs">目标 {targets.calories} kcal</p>
            </div>
            <div className="text-right flex-shrink-0">
              <div className={`text-lg font-bold ${isOverBudget ? 'text-red-500' : 'text-emerald-600'}`}>
                {percentages.calories || 0}%
              </div>
              <p className={`text-xs ${isOverBudget ? 'text-red-400' : 'text-gray-400'}`}>
                {isOverBudget ? '已超标' : '未超标'}
              </p>
            </div>
          </div>
        </div>

        {/* 日摄入汇总 - 环形图 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
          <div className="flex items-center gap-2 mb-4">
            <div className="w-8 h-8 bg-emerald-100 rounded-lg flex items-center justify-center">
              <TrendingUp className="w-4 h-4 text-emerald-600" />
            </div>
            <div>
              <h2 className="font-semibold text-gray-800 text-sm">日摄入汇总</h2>
              <p className="text-xs text-gray-400">营养素摄入进度</p>
            </div>
            <span className="ml-auto text-[10px] text-gray-400">{todayShortDisplay}</span>
          </div>

          {/* 环形进度 */}
          <div className="grid grid-cols-4 gap-1 mb-4">
            {chartData.map((item) => (
              <div key={item.name} className="text-center">
                <div className="relative w-10 h-10 mx-auto mb-1">
                  <svg className="w-10 h-10 -rotate-90" viewBox="0 0 40 40">
                    <circle cx="20" cy="20" r="18" fill="none" stroke="#f3f4f6" strokeWidth="4" />
                    <circle
                      cx="20"
                      cy="20"
                      r="18"
                      fill="none"
                      stroke={item.color}
                      strokeWidth="4"
                      strokeDasharray={`${(Math.min(item.percentage || 0, 100) / 100) * 113.1} 113.1`}
                      strokeLinecap="round"
                      className="transition-all duration-500"
                    />
                  </svg>
                  <span className="absolute inset-0 flex items-center justify-center text-[10px] font-semibold text-gray-700">
                    {item.percentage || 0}%
                  </span>
                </div>
                <p className="text-[10px] text-gray-500">{item.name}</p>
                <p className="text-[10px] text-gray-400">{item.value || 0}{item.unit}</p>
              </div>
            ))}
          </div>

          {/* 热量进度条 */}
          <div className="pt-3 border-t border-gray-100">
            <div className="flex items-center justify-between text-xs mb-1.5">
              <span className="text-gray-500">热量进度</span>
              <span className="font-semibold text-gray-800">
                {nutrition.calories || 0} / {targets.calories} kcal
              </span>
            </div>
            <div className="h-2 bg-gray-100 rounded-full overflow-hidden">
              <div
                className={`h-full rounded-full transition-all duration-500 ${
                  percentages.calories <= 80 ? 'bg-emerald-400' :
                  percentages.calories <= 100 ? 'bg-amber-400' :
                  'bg-red-400'
                }`}
                style={{ width: `${Math.min(percentages.calories || 0, 100)}%` }}
              />
            </div>
            <p className="text-[10px] text-gray-400 mt-1 text-right">
              {percentages.calories || 0}% 已摄入
            </p>
          </div>
        </div>

        {/* 历史汇总 - 真实数据 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
          <div className="flex items-center gap-2 mb-3">
            <div className="w-8 h-8 bg-violet-100 rounded-lg flex items-center justify-center">
              <Calendar className="w-4 h-4 text-violet-600" />
            </div>
            <div>
              <h2 className="font-semibold text-gray-800 text-sm">历史汇总</h2>
              <p className="text-xs text-gray-400">近7天数据</p>
            </div>
            <span className="ml-auto text-[10px] text-gray-400">近7天</span>
          </div>

          <div className="space-y-2 max-h-64 overflow-y-auto">
            {last7Days.map((day) => {
              // 判断是否为好的一天（热量在目标的80%-100%之间）
              const targetRange = targets.calories * 0.8;
              const isGoodDay = day.hasData && day.totalCalories >= targetRange && day.totalCalories <= targets.calories;
              const isUnderTarget = day.hasData && day.totalCalories < targetRange;

              return (
                <div
                  key={day.date}
                  className={`p-2.5 rounded-xl transition-colors cursor-pointer ${
                    day.hasData ? 'bg-gray-50 hover:bg-emerald-50' : 'bg-gray-50 opacity-60'
                  }`}
                >
                  <div className="flex items-center justify-between mb-1.5">
                    <div className="flex items-center gap-2">
                      <span className={`w-8 h-8 rounded-lg flex items-center justify-center text-[10px] font-semibold ${
                        day.isToday ? 'bg-emerald-500 text-white' : 'bg-white text-gray-600'
                      }`}>
                        {day.shortDay}
                      </span>
                      <div>
                        <p className="text-xs font-medium text-gray-800">{day.date.slice(5)}</p>
                        <p className="text-[10px] text-gray-400">
                          {day.hasData ? `${day.mealCount} 餐` : '暂无记录'}
                        </p>
                      </div>
                    </div>
                    <div className="flex items-center gap-1">
                      {day.hasData ? (
                        isGoodDay ? (
                          <TrendingDown className="w-3 h-3 text-emerald-500" />
                        ) : isUnderTarget ? (
                          <TrendingDown className="w-3 h-3 text-blue-500" />
                        ) : (
                          <TrendingUp className="w-3 h-3 text-orange-500" />
                        )
                      ) : (
                        <span className="text-xs text-gray-400">--</span>
                      )}
                      <span className={`text-xs font-semibold ${
                        !day.hasData ? 'text-gray-400' :
                        isGoodDay ? 'text-emerald-600' :
                        isUnderTarget ? 'text-blue-600' : 'text-orange-600'
                      }`}>
                        {day.hasData ? `${day.totalCalories}kcal` : '暂无'}
                      </span>
                    </div>
                  </div>
                  {/* 营养比例条 */}
                  {day.hasData && day.totalCalories > 0 && (
                    <div className="flex gap-0.5 h-1.5 rounded-full overflow-hidden">
                      <div
                        className="bg-pink-400 rounded-full"
                        style={{ width: `${safePercent(day.totalProtein * 4, day.totalCalories)}%` }}
                      />
                      <div
                        className="bg-amber-400 rounded-full"
                        style={{ width: `${safePercent(day.totalCarbs * 4, day.totalCalories)}%` }}
                      />
                      <div
                        className="bg-blue-400 rounded-full"
                        style={{ width: `${safePercent(day.totalFat * 9, day.totalCalories)}%` }}
                      />
                    </div>
                  )}
                  {!day.hasData && (
                    <div className="h-1.5 bg-gray-100 rounded-full" />
                  )}
                </div>
              );
            })}
          </div>
        </div>

        {/* 今日摄入详细 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4">
          <div className="flex items-center gap-2 mb-4">
            <div className="w-8 h-8 bg-emerald-100 rounded-lg flex items-center justify-center">
              <Calculator className="w-4 h-4 text-emerald-600" />
            </div>
            <h2 className="font-semibold text-gray-800 text-sm">今日摄入</h2>
          </div>

          <div className="space-y-3">
            {nutrientItems.map((item) => {
              const IconComponent = item.icon;
              const colors = colorClasses[item.color];
              return (
                <div key={item.label} className="flex items-center gap-3">
                  <div className={`w-9 h-9 rounded-xl ${colors.bg} flex items-center justify-center flex-shrink-0`}>
                    <IconComponent className={`w-4 h-4 ${colors.text}`} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between mb-1">
                      <span className="text-xs text-gray-600">{item.label}</span>
                      <span className="text-xs font-medium text-gray-800">
                        {item.value || 0}/{item.target}{item.unit}
                      </span>
                    </div>
                    <div className="h-1.5 bg-gray-100 rounded-full overflow-hidden">
                      <div
                        className={`h-full ${colors.bar} rounded-full transition-all duration-500`}
                        style={{ width: `${Math.min(item.percentage || 0, 100)}%` }}
                      />
                    </div>
                  </div>
                  <span className={`w-10 text-right text-xs font-semibold ${colors.text} flex-shrink-0`}>
                    {item.percentage || 0}%
                  </span>
                </div>
              );
            })}
          </div>

          <button
            onClick={async () => {
              if (hasCheckedInToday) {
                showToast('今日已汇总打卡', 'info');
                return;
              }
              try {
                const result = await submitDailyCheckIn();
                if (result.success) {
                  setCheckInResult({ days: result.days || 1 });
                  setShowCheckInSuccess(true);
                } else {
                  // 后端返回"今日已打卡"等提示
                  showToast(result.message || '打卡失败', 'info');
                }
              } catch (error) {
                console.error('❌ 打卡失败:', error);
                showToast(error.message || '打卡失败，请重试', 'error');
              }
            }}
            className={`w-full mt-4 py-3 rounded-xl font-medium shadow-sm active:scale-[0.98] transition-all flex items-center justify-center gap-2 text-sm ${
              hasCheckedInToday
                ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
                : 'bg-emerald-500 text-white hover:shadow-md'
            }`}
          >
            <CheckCircle className="w-4 h-4" />
            {hasCheckedInToday ? '今日已汇总' : '提交汇总'}
          </button>

          <div className="mt-3 p-2.5 bg-emerald-50 rounded-xl">
            <p className="text-[10px] text-emerald-700">
              💡 温馨提示：保持均衡营养摄入，有助于维持血糖稳定
            </p>
          </div>
        </div>

        <div className="h-6" />
      </div>

          {/* 打卡成功弹窗 */}
          {showCheckInSuccess && (
            <>
              <div
                className="fixed inset-0 bg-black/50 backdrop-blur-sm z-[9999] flex items-center justify-center"
                onClick={() => setShowCheckInSuccess(false)}
              />
              <div className="fixed inset-x-4 z-[10000] bg-white rounded-2xl shadow-2xl max-w-xs mx-auto overflow-hidden"
                style={{ top: '50%', transform: 'translateY(-50%)' }}>
                <div className="p-6 flex flex-col items-center text-center">
                  {/* 成功图标 - CheckCircle */}
                  <div className="w-20 h-20 bg-gradient-to-br from-emerald-400 to-teal-500 rounded-full flex items-center justify-center mb-4 shadow-lg shadow-emerald-200/50">
                    <CheckCircle size={40} className="text-white" />
                  </div>
                  <h3 className="text-xl font-bold text-gray-800 mb-2">打卡成功</h3>
                  <p className="text-sm text-gray-500 mb-1">今日已打卡，离健康更进一步！</p>
                  <p className="text-2xl font-bold text-emerald-600 my-3">
                    累计 <span className="text-3xl">{checkInResult.days}</span> 天
                  </p>
                  <p className="text-xs text-gray-400 mb-4">坚持打卡，健康生活！</p>
                  <button
                    onClick={() => setShowCheckInSuccess(false)}
                    className="w-full py-3 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-500 text-white font-bold shadow-lg shadow-emerald-200/50 active:scale-[0.98] transition-all"
                  >
                    开心收下！
                  </button>
                </div>
              </div>
            </>
          )}
    </div>
  );
}
