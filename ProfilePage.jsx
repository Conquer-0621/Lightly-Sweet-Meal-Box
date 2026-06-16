import React, { useState, useMemo } from 'react';
import { ChevronLeft, ChevronRight, ChevronDown, ChevronUp, Calendar } from 'lucide-react';
import useMealStore, { getBeijingDate, getBeijingDateObj } from '../store/useMealStore';

// ============================================================
// 日历选择器组件 - 可展开/折叠的全月视图
// ============================================================
export default function CalendarSelector() {
  const { selectedDate, setSelectedDate, records } = useMealStore();
  const [isExpanded, setIsExpanded] = useState(false);
  const [viewYear, setViewYear] = useState(new Date().getFullYear());
  const [viewMonth, setViewMonth] = useState(new Date().getMonth() + 1);

  const todayStr = getBeijingDate();

  // 检查某天是否有任何餐次有数据
  const hasAnyMealOnDate = (date) => {
    const dayData = records[date];
    if (!dayData) return false;
    return Object.values(dayData).some(arr => arr && arr.length > 0);
  };

  // 周视图日期列表（最近7天）
  const weekDateList = useMemo(() => {
    const dates = [];
    const today = getBeijingDateObj();
    for (let i = 6; i >= 0; i--) {
      const d = new Date(today);
      d.setDate(d.getDate() - i);
      const cstDate = getBeijingDateObj(d);
      dates.push({
        date: getBeijingDate(cstDate),
        day: cstDate.getDate(),
        weekDay: ['日', '一', '二', '三', '四', '五', '六'][cstDate.getDay()],
        isToday: getBeijingDate(cstDate) === todayStr,
      });
    }
    return dates;
  }, [todayStr]);

  // 获取指定年月的日历网格数据
  const calendarGrid = useMemo(() => {
    const firstDay = new Date(viewYear, viewMonth - 1, 1);
    const lastDay = new Date(viewYear, viewMonth, 0);
    const startWeekDay = firstDay.getDay();
    const totalDays = lastDay.getDate();

    const days = [];

    // 上月空白填充
    for (let i = 0; i < startWeekDay; i++) {
      const prevDate = new Date(viewYear, viewMonth - 1, -startWeekDay + i + 1);
      days.push({
        day: prevDate.getDate(),
        date: null,
        isCurrentMonth: false,
      });
    }

    // 当月日期
    for (let d = 1; d <= totalDays; d++) {
      const dateStr = `${viewYear}-${String(viewMonth).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
      days.push({
        day: d,
        date: dateStr,
        isCurrentMonth: true,
        isToday: dateStr === todayStr,
        hasData: hasAnyMealOnDate(dateStr),
      });
    }

    // 下月空白填充（补满6行）
    const remaining = 42 - days.length;
    for (let i = 1; i <= remaining; i++) {
      days.push({
        day: i,
        date: null,
        isCurrentMonth: false,
      });
    }

    return days;
  }, [viewYear, viewMonth, todayStr, records]);

  // 切换到上个月
  const goToPrevMonth = () => {
    if (viewMonth === 1) {
      setViewYear(viewYear - 1);
      setViewMonth(12);
    } else {
      setViewMonth(viewMonth - 1);
    }
  };

  // 切换到下个月
  const goToNextMonth = () => {
    if (viewMonth === 12) {
      setViewYear(viewYear + 1);
      setViewMonth(1);
    } else {
      setViewMonth(viewMonth + 1);
    }
  };

  // 点击"今天"按钮
  const goToToday = () => {
    const today = getBeijingDateObj();
    setViewYear(today.getFullYear());
    setViewMonth(today.getMonth() + 1);
    setSelectedDate(todayStr);
    setIsExpanded(false);
  };

  // 点击选中日期
  const handleSelectDate = (dateStr) => {
    if (dateStr) {
      setSelectedDate(dateStr);
      setIsExpanded(false);
    }
  };

  // 切换展开状态
  const toggleExpand = () => {
    if (!isExpanded) {
      // 展开时，同步视图到当前选中日期
      const [y, m] = selectedDate.split('-');
      setViewYear(parseInt(y, 10));
      setViewMonth(parseInt(m, 10));
    }
    setIsExpanded(!isExpanded);
  };

  const weekDays = ['日', '一', '二', '三', '四', '五', '六'];

  return (
    <div className="bg-white rounded-2xl shadow-sm border border-gray-100 px-4 py-3">
      {/* ============================================================ */}
      {/* 头部：可点击的日期选择器 */}
      {/* ============================================================ */}
      <div
        className="flex items-center justify-between mb-2 cursor-pointer active:opacity-80"
        onClick={toggleExpand}
      >
        <div className="flex items-center gap-2">
          <Calendar size={16} className="text-emerald-500" />
          <span className="text-xs font-medium text-gray-500">选择日期</span>
        </div>
        <div className="flex items-center gap-2">
          {selectedDate === todayStr && (
            <span className="text-[10px] px-2 py-0.5 bg-emerald-100 text-emerald-600 rounded-full font-medium">
              今天
            </span>
          )}
          {isExpanded ? (
            <ChevronUp size={18} className="text-gray-400" />
          ) : (
            <ChevronDown size={18} className="text-gray-400" />
          )}
        </div>
      </div>

      {/* ============================================================ */}
      {/* 单行周视图（折叠状态） */}
      {/* ============================================================ */}
      {!isExpanded && (
        <div className="flex items-center gap-1 overflow-x-auto pb-1 -mx-1 px-1">
          {weekDateList.map((item) => {
            const isSelected = item.date === selectedDate;
            const hasData = hasAnyMealOnDate(item.date);
            return (
              <button
                key={item.date}
                onClick={() => setSelectedDate(item.date)}
                className={`flex-shrink-0 w-11 h-14 rounded-xl text-center transition-all active:scale-95 flex flex-col items-center justify-center gap-0.5 ${
                  isSelected
                    ? 'bg-emerald-500 text-white shadow-md'
                    : 'bg-gray-50 hover:bg-gray-100'
                }`}
              >
                <div className={`text-[10px] ${isSelected ? 'text-white/70' : 'text-gray-400'}`}>
                  周{item.weekDay}
                </div>
                <div className={`text-sm font-bold ${isSelected ? 'text-white' : 'text-gray-700'}`}>
                  {item.day}
                </div>
                {hasData && !isSelected && (
                  <div className="w-1 h-1 rounded-full bg-emerald-400" />
                )}
              </button>
            );
          })}
        </div>
      )}

      {/* ============================================================ */}
      {/* 全月视图（展开状态） */}
      {/* ============================================================ */}
      {isExpanded && (
        <div className="animate-fade-in">
          {/* 月份切换控制栏 */}
          <div className="flex items-center justify-between mb-3">
            <button
              onClick={goToPrevMonth}
              className="p-1.5 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 active:bg-gray-200"
            >
              <ChevronLeft className="w-5 h-5" />
            </button>
            <div className="text-sm font-semibold text-gray-700">
              {viewYear}年{viewMonth}月
            </div>
            <button
              onClick={goToNextMonth}
              className="p-1.5 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 active:bg-gray-200"
            >
              <ChevronRight className="w-5 h-5" />
            </button>
          </div>

          {/* 星期表头 */}
          <div className="grid grid-cols-7 gap-1 mb-2">
            {weekDays.map((day) => (
              <div
                key={day}
                className="text-center text-xs text-gray-400 font-medium py-1"
              >
                {day}
              </div>
            ))}
          </div>

          {/* 日期网格 */}
          <div className="grid grid-cols-7 gap-1">
            {calendarGrid.map((item, index) => {
              const isSelected = item.date === selectedDate;
              const isToday = item.isToday;

              return (
                <button
                  key={index}
                  onClick={() => handleSelectDate(item.date)}
                  disabled={!item.isCurrentMonth}
                  className={`
                    relative h-9 rounded-lg text-center text-sm transition-all active:scale-90
                    ${!item.isCurrentMonth ? 'text-gray-300 cursor-default' : ''}
                    ${item.isCurrentMonth && !isSelected ? 'text-gray-700 hover:bg-emerald-50 active:bg-emerald-100' : ''}
                    ${isSelected ? 'bg-emerald-500 text-white font-semibold shadow-sm active:scale-90' : ''}
                    ${isToday && !isSelected ? 'ring-1 ring-emerald-400 ring-offset-1' : ''}
                  `}
                >
                  {item.day}
                  {/* 今日小圆点 */}
                  {isToday && !isSelected && (
                    <div className="absolute bottom-0.5 left-1/2 -translate-x-1/2 w-1 h-1 rounded-full bg-emerald-500" />
                  )}
                  {/* 有数据标记 */}
                  {item.hasData && !isSelected && (
                    <div className="absolute top-0.5 right-0.5 w-1.5 h-1.5 rounded-full bg-emerald-400" />
                  )}
                </button>
              );
            })}
          </div>

          {/* 底部快捷操作栏 */}
          <div className="flex items-center justify-between mt-3 pt-2 border-t border-gray-100">
            <div className="text-xs text-gray-400">
              <span className="inline-block w-2 h-2 rounded-full bg-emerald-400 mr-1" />
              已记录
            </div>
            <button
              onClick={goToToday}
              className="text-xs px-3 py-1.5 bg-emerald-100 text-emerald-600 rounded-full font-medium hover:bg-emerald-200 transition-colors active:scale-95"
            >
              回到今天
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
