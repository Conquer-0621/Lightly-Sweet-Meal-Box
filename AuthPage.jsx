import React, { useEffect } from 'react';
import useMealStore from './store/useMealStore';
import BottomTabBar from './components/layout/BottomTabBar';
import HomePage from './components/pages/HomePage';
import IngredientPage from './components/pages/IngredientPage';
import RecordPage from './components/pages/RecordPage';
import StatsPage from './components/pages/StatsPage';
import ProfilePage from './components/pages/ProfilePage';
import AuthPage from './components/pages/AuthPage';

// 应用初始化组件
function AppInitializer({ children }) {
  const { initializeApp, isInitialized, isLoading } = useMealStore();
  
  useEffect(() => {
    initializeApp();
  }, []);
  
  if (!isInitialized) {
    return (
      <div className="min-h-screen bg-white max-w-md mx-auto flex items-center justify-center">
        <div className="text-center">
          <div className="w-12 h-12 border-4 border-emerald-500 border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
          <p className="text-gray-500 text-sm">加载中...</p>
        </div>
      </div>
    );
  }
  
  return children;
}

function Toast() {
  const { toast } = useMealStore();
  if (!toast.show) return null;

  const bgMap = {
    success: 'bg-emerald-500',
    error: 'bg-red-500',
    info: 'bg-gray-800/90',
  };

  return (
    <div className="fixed top-4 left-1/2 -translate-x-1/2 z-[100] animate-toast-slide">
      <div className={`${bgMap[toast.type] || bgMap.info} text-white text-xs px-4 py-2.5 rounded-full shadow-lg backdrop-blur-sm max-w-xs text-center`}>
        {toast.message}
      </div>
    </div>
  );
}

function App() {
  const { activeTab, isAuthenticated } = useMealStore();

  // 未登录：显示登录/注册页面
  if (!isAuthenticated) {
    return (
      <div className="min-h-screen bg-white max-w-md mx-auto relative">
        <AuthPage />
        <Toast />
        <style>{`
          @keyframes toast-slide {
            from { opacity: 0; transform: translate(-50%, -10px); }
            to { opacity: 1; transform: translate(-50%, 0); }
          }
          .animate-toast-slide { animation: toast-slide 0.25s ease-out; }
        `}</style>
      </div>
    );
  }

  // 已登录：渲染主应用 + Tab 导航
  const renderPage = () => {
    switch (activeTab) {
      case 'home':
        return <HomePage />;
      case 'ingredients':
        return <IngredientPage />;
      case 'record':
        return <RecordPage />;
      case 'stats':
        return <StatsPage />;
      case 'profile':
        return <ProfilePage />;
      default:
        return <HomePage />;
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 max-w-md mx-auto relative">
      <div className="pb-20">
        {renderPage()}
      </div>
      <BottomTabBar />
      <Toast />
      <style>{`
        @keyframes toast-slide {
          from { opacity: 0; transform: translate(-50%, -10px); }
          to { opacity: 1; transform: translate(-50%, 0); }
        }
        .animate-toast-slide { animation: toast-slide 0.25s ease-out; }
      `}</style>
    </div>
  );
}

// 使用 AppInitializer 包装 App，确保初始化逻辑执行
function AppWrapper() {
  return (
    <AppInitializer>
      <App />
    </AppInitializer>
  );
}

export default AppWrapper;
