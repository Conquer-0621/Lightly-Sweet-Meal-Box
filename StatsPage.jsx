import React from 'react';
import { Home, Leaf, BookOpen, BarChart3, User } from 'lucide-react';
import useMealStore from '../../store/useMealStore';

const tabs = [
  { id: 'home', label: '主页', icon: Home },
  { id: 'ingredients', label: '食材', icon: Leaf },
  { id: 'record', label: '记录', icon: BookOpen },
  { id: 'stats', label: '统计', icon: BarChart3 },
  { id: 'profile', label: '我的', icon: User },
];

export default function BottomTabBar() {
  const { activeTab, setActiveTab } = useMealStore();

  return (
    <div
      className="fixed bottom-0 left-0 right-0 z-50 bg-white border-t border-gray-200 shadow-[0_-2px_12px_rgba(0,0,0,0.06)]"
      style={{ maxWidth: 448, margin: '0 auto' }}
    >
      <div className="flex items-stretch">
        {tabs.map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`
                relative flex-1 flex flex-col items-center justify-center py-2.5 gap-0.5
                transition-all duration-150 active:scale-90 select-none
                ${isActive ? 'text-pink-500' : 'text-gray-400 hover:text-gray-600'}
              `}
            >
              {/* 激活指示条 */}
              {isActive && (
                <div className="absolute top-0 left-1/2 -translate-x-1/2 w-8 h-0.5 bg-pink-500 rounded-full" />
              )}
              <Icon
                size={21}
                strokeWidth={isActive ? 2.5 : 2}
                className="transition-transform duration-150"
              />
              <span
                className={`
                  text-[10px] font-medium transition-all duration-150 leading-none
                  ${isActive ? 'text-pink-500 font-semibold' : 'text-gray-400'}
                `}
              >
                {tab.label}
              </span>
            </button>
          );
        })}
      </div>
    </div>
  );
}
