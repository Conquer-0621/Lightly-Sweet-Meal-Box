import React, { useState, useRef } from 'react';
import {
  User, Scale, Target, Settings, Shield, LogOut,
  ChevronRight, Edit2, Award, Heart, Bell, HelpCircle,
  Info, Star, X, Eye, EyeOff, Camera
} from 'lucide-react';
import useMealStore, { getBeijingDate, calculateNutritionGoals } from '../../store/useMealStore';
import RecipeDetailModal from '../RecipeDetailModal';

// ============================================================
// 工具函数：性别标签（纯文字，不依赖不存在的小图标）
// ============================================================
function GenderBadge({ gender }) {
  if (gender === '男') {
    return (
      <span className="inline-flex items-center px-2 py-0.5 bg-blue-50 text-blue-600 text-xs font-medium rounded-full">
        ♂ 男
      </span>
    );
  }
  if (gender === '女') {
    return (
      <span className="inline-flex items-center px-2 py-0.5 bg-pink-50 text-pink-600 text-xs font-medium rounded-full">
        ♀ 女
      </span>
    );
  }
  return (
    <span className="inline-flex items-center px-2 py-0.5 bg-gray-50 text-gray-400 text-xs font-medium rounded-full">
      ─ 保密
    </span>
  );
}

// ============================================================
// 通用 Modal 基础组件
// ============================================================
function Modal({ visible, onClose, title, children }) {
  if (!visible) return null;
  return (
    <>
      <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-[9999]" onClick={onClose} />
      <div className="fixed inset-x-4 top-1/2 -translate-y-1/2 z-[10000] bg-white rounded-2xl shadow-2xl max-w-md mx-auto max-h-[80vh] overflow-hidden flex flex-col">
        <div className="flex items-center justify-between px-5 py-4 border-b border-gray-100">
          <h3 className="text-lg font-bold text-gray-800">{title}</h3>
          <button onClick={onClose} className="p-1.5 hover:bg-gray-100 rounded-lg transition-colors">
            <X size={20} className="text-gray-400" />
          </button>
        </div>
        <div className="flex-1 overflow-y-auto p-5">
          {children}
        </div>
      </div>
    </>
  );
}

// ============================================================
// 身体信息录入弹窗
// ============================================================
function BodyInfoModal({ visible, onClose }) {
  const { bodyInfo, updateBodyMetrics, showToast } = useMealStore();
  const [height, setHeight] = useState(bodyInfo.height || 170);
  const [weight, setWeight] = useState(bodyInfo.weight || 65);

  const handleSubmit = () => {
    if (!height || !weight || height <= 0 || weight <= 0) {
      showToast('请输入有效的身高和体重', 'error');
      return;
    }
    updateBodyMetrics(Number(height), Number(weight));
    showToast('营养目标已根据身体信息重新计算', 'success');
    onClose();
  };

  const preview = calculateNutritionGoals(Number(height), Number(weight));

  return (
    <Modal visible={visible} onClose={onClose} title="录入身体信息">
      <div className="space-y-5">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">身高 (cm)</label>
          <input
            type="number"
            value={height}
            onChange={(e) => setHeight(e.target.value)}
            className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
            placeholder="请输入身高"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">体重 (kg)</label>
          <input
            type="number"
            value={weight}
            onChange={(e) => setWeight(e.target.value)}
            className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
            placeholder="请输入体重"
          />
        </div>
        <div className="bg-gradient-to-br from-emerald-50 to-teal-50 rounded-xl p-4 border border-emerald-100">
          <p className="text-xs text-emerald-600 font-medium mb-3">📊 计算预览</p>
          <div className="grid grid-cols-2 gap-3 text-sm">
            <div className="bg-white rounded-lg p-2.5 text-center">
              <div className="text-emerald-600 font-bold">{preview.bmi}</div>
              <div className="text-xs text-gray-400">BMI指数</div>
            </div>
            <div className="bg-white rounded-lg p-2.5 text-center">
              <div className="text-orange-500 font-bold">{preview.userGoals.calories}</div>
              <div className="text-xs text-gray-400">千卡/天</div>
            </div>
            <div className="bg-white rounded-lg p-2.5 text-center">
              <div className="text-amber-500 font-bold">{preview.userGoals.carbs}g</div>
              <div className="text-xs text-gray-400">碳水</div>
            </div>
            <div className="bg-white rounded-lg p-2.5 text-center">
              <div className="text-rose-500 font-bold">{preview.userGoals.protein}g</div>
              <div className="text-xs text-gray-400">蛋白质</div>
            </div>
          </div>
          <p className="text-xs text-gray-400 mt-3 text-center">
            {preview.bmi < 18.5 ? '偏瘦方案 · 增重目标' : preview.bmi <= 23.9 ? '正常方案 · 维持目标' : '减重方案 · 控制热量'}
          </p>
        </div>
        <button
          onClick={handleSubmit}
          className="w-full py-3.5 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-500 text-white font-bold text-base shadow-lg shadow-emerald-200/50 active:scale-[0.98] transition-all"
        >
          重新计算营养目标
        </button>
      </div>
    </Modal>
  );
}

// ============================================================
// 个人信息弹窗（完整版：头像 + 昵称 + 性别）
// ============================================================
function PersonalInfoModal({ visible, onClose }) {
  const { currentUser, updateCurrentUser, showToast } = useMealStore();

  const [nickname, setNickname] = useState(currentUser?.nickname || currentUser?.username || '');
  const [avatar, setAvatar] = useState(currentUser?.avatar || '');
  const [gender, setGender] = useState(currentUser?.gender || '保密');

  // 性别选项配置
  const genderOptions = [
    { value: '男', label: '男', activeBg: 'bg-blue-500', activeText: 'text-white', textColor: 'text-blue-600', bg: 'bg-blue-50' },
    { value: '女', label: '女', activeBg: 'bg-pink-500', activeText: 'text-white', textColor: 'text-pink-600', bg: 'bg-pink-50' },
    { value: '保密', label: '保密', activeBg: 'bg-gray-500', activeText: 'text-white', textColor: 'text-gray-600', bg: 'bg-gray-50' },
  ];

  // Q版预设头像（来自 DiceBear API）
  const presetAvatars = [
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star1',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star2',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star3',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star4',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star5',
  ];

  // 本地上传头像
  const fileInputRef = useRef(null);
  const handleAvatarUpload = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      showToast('请选择图片文件', 'error');
      return;
    }
    const url = URL.createObjectURL(file);
    setAvatar(url);
  };

  // 同步 currentUser 最新值到表单
  React.useEffect(() => {
    if (visible && currentUser) {
      setNickname(currentUser.nickname || currentUser.username || '');
      setAvatar(currentUser.avatar || '');
      setGender(currentUser.gender || '保密');
    }
  }, [visible, currentUser]);


  const handleSave = async () => {
    if (!nickname.trim()) {
      showToast('请输入昵称', 'error');
      return;
    }
    try {
      const result = await updateCurrentUser({
        nickname: nickname.trim(),
        avatar,
        gender,
      });
      if (result.success) {
        showToast(result.message, 'success');
        onClose();
      } else {
        showToast(result.message, 'error');
      }
    } catch (error) {
      console.error('❌ 保存个人信息异常:', error);
      showToast('保存失败，请重试', 'error');
    }
  };

  return (
    <Modal visible={visible} onClose={onClose} title="编辑个人信息">
      <div className="space-y-5">
        {/* 头像选择 */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-3">修改头像</label>

          {/* 当前头像预览 */}
          <div className="flex justify-center mb-3">
            <div
              className="w-20 h-20 rounded-full overflow-hidden border-2 border-emerald-200 shadow-sm cursor-pointer bg-gray-50 flex items-center justify-center hover:border-emerald-400 transition-colors"
              onClick={() => fileInputRef.current?.click()}
            >
              {avatar ? (
                <img src={avatar} alt="当前头像" className="w-full h-full object-cover" />
              ) : (
                <span className="text-gray-300 text-3xl">+</span>
              )}
            </div>
          </div>

          {/* Q版预设头像 */}
          <div className="flex gap-2 flex-wrap justify-center mb-2">
            {presetAvatars.map((url, idx) => (
              <button
                key={idx}
                onClick={() => setAvatar(url)}
                className={`w-10 h-10 rounded-full overflow-hidden border-2 transition-all hover:scale-110 ${
                  avatar === url ? 'border-emerald-400 shadow-sm' : 'border-gray-200'
                }`}
              >
                <img src={url} alt={`预设头像${idx + 1}`} className="w-full h-full" />
              </button>
            ))}
          </div>

          <p className="text-xs text-gray-400 text-center flex items-center justify-center gap-1">
            <Camera size={12} /> 点击头像或使用上方预设选择 · 也可上传本地图片
          </p>
          <input
            ref={fileInputRef}
            type="file"
            accept="image/*"
            className="hidden"
            onChange={handleAvatarUpload}
          />
        </div>

        {/* 昵称 */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">修改昵称</label>
          <input
            type="text"
            value={nickname}
            onChange={(e) => setNickname(e.target.value)}
            className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
            placeholder="请输入昵称"
            maxLength={20}
          />
        </div>

        {/* 性别 */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">性别</label>
          <div className="flex gap-2">
            {genderOptions.map((opt) => {
              const isActive = gender === opt.value;
              return (
                <button
                  key={opt.value}
                  type="button"
                  onClick={() => setGender(opt.value)}
                  className={`flex-1 py-2.5 rounded-xl text-sm font-medium border-2 transition-all ${
                    isActive
                      ? `${opt.activeBg} ${opt.activeText} border-transparent`
                      : `${opt.bg} ${opt.textColor} border-transparent`
                  }`}
                >
                  {opt.label}
                </button>
              );
            })}
          </div>
        </div>

        {/* 保存按钮 */}
        <button
          onClick={handleSave}
          className="w-full py-3.5 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-500 text-white font-bold text-base shadow-lg shadow-emerald-200/50 active:scale-[0.98] transition-all"
        >
          保存修改
        </button>
      </div>
    </Modal>
  );
}

// ============================================================
// 账号安全弹窗
// ============================================================
function AccountSecurityModal({ visible, onClose }) {
  const { showToast, changePassword } = useMealStore();
  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [phone, setPhone] = useState('');
  const [showOldPwd, setShowOldPwd] = useState(false);
  const [showNewPwd, setShowNewPwd] = useState(false);

  const handleSave = async () => {
    console.log('🟢 准备修改密码, 参数:', { oldPassword, newPassword, phone });
    
    if (!oldPassword || !newPassword) {
      alert('原密码和新密码不能为空！');
      return;
    }
    
    try {
      const result = await changePassword(oldPassword, newPassword);
      console.log('🔵 修改密码结果:', result);
      
      if (result.success) {
        showToast(result.message || '密码修改成功', 'success');
        setOldPassword('');
        setNewPassword('');
        onClose();
      } else {
        showToast(result.message || '密码修改失败', 'error');
      }
    } catch (error) {
      console.error('❌ 修改密码异常:', error);
      showToast(error.message || '修改失败，请重试', 'error');
    }
  };

  return (
    <Modal visible={visible} onClose={onClose} title="账号安全">
      <div className="space-y-5">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">原密码</label>
          <div className="relative">
            <input
              type={showOldPwd ? 'text' : 'password'}
              value={oldPassword}
              onChange={(e) => setOldPassword(e.target.value)}
              className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent pr-12"
              placeholder="请输入原密码"
              autoComplete="off"
            />
            <button
              type="button"
              onClick={() => setShowOldPwd(!showOldPwd)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
            >
              {showOldPwd ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">新密码</label>
          <div className="relative">
            <input
              type={showNewPwd ? 'text' : 'password'}
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent pr-12"
              placeholder="请输入新密码（至少6位）"
              autoComplete="off"
            />
            <button
              type="button"
              onClick={() => setShowNewPwd(!showNewPwd)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
            >
              {showNewPwd ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">绑定手机号</label>
          <input
            type="tel"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
            placeholder="请输入手机号"
          />
        </div>
        <button
          onClick={handleSave}
          className="w-full py-3.5 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-500 text-white font-bold text-base shadow-lg shadow-emerald-200/50 active:scale-[0.98] transition-all"
        >
          保存设置
        </button>
      </div>
    </Modal>
  );
}

// ============================================================
// 我的收藏弹窗
// ============================================================
function FavoritesModal({ visible, onClose, onViewRecipe }) {
  const { favoriteRecipes, setSelectedRecipe, showToast } = useMealStore();

  const handleViewRecipe = (recipe) => {
    setSelectedRecipe(recipe);
    onClose();
    if (onViewRecipe) onViewRecipe(recipe);
  };

  const handleRemoveFavorite = (e, recipe) => {
    e.stopPropagation();
    const { toggleFavorite } = useMealStore.getState();
    toggleFavorite(recipe);
    showToast('已取消收藏', 'info');
  };

  return (
    <Modal visible={visible} onClose={onClose} title={`我的收藏 (${favoriteRecipes.length})`}>
      <div className="space-y-3">
        {favoriteRecipes.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-12 text-gray-400">
            <Heart size={48} className="mb-3 opacity-30" />
            <p className="text-sm font-medium text-gray-500">暂无收藏</p>
            <p className="text-xs text-gray-400 mt-1">去食谱详情页添加收藏吧</p>
          </div>
        ) : (
          favoriteRecipes.map((recipe, idx) => (
            <div
              key={recipe.id || recipe.title || idx}
              onClick={() => handleViewRecipe(recipe)}
              className="flex gap-3 p-3 bg-gray-50 rounded-xl hover:bg-emerald-50 cursor-pointer transition-colors active:scale-[0.98]"
            >
              <div className="w-16 h-16 bg-gradient-to-br from-emerald-100 to-teal-50 rounded-xl flex items-center justify-center flex-shrink-0">
                <span className="text-2xl">🍱</span>
              </div>
              <div className="flex-1 min-w-0">
                <h4 className="font-semibold text-gray-800 text-sm truncate">
                  {recipe.title || recipe.name || recipe.cp_name}
                </h4>
                <div className="flex items-center gap-2 mt-1 text-xs text-gray-400">
                  <span className="text-orange-500">{recipe.calories || 0}kcal</span>
                  <span>·</span>
                  <span className="text-amber-600">GI {recipe.gi || 35}</span>
                </div>
                <div className="flex gap-1 mt-1.5">
                  <span className="text-[10px] px-1.5 py-0.5 bg-emerald-100 text-emerald-600 rounded">
                    碳水{recipe.carbs || 0}g
                  </span>
                  <span className="text-[10px] px-1.5 py-0.5 bg-rose-100 text-rose-600 rounded">
                    蛋白{recipe.protein || 0}g
                  </span>
                </div>
              </div>
              <button
                onClick={(e) => handleRemoveFavorite(e, recipe)}
                className="p-1.5 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-colors self-center"
              >
                <Heart size={18} className="fill-red-500 text-red-500" />
              </button>
            </div>
          ))
        )}
      </div>
    </Modal>
  );
}

// ============================================================
// 设置项组件
// ============================================================
const SettingItem = ({ icon: Icon, label, value, onClick, badge, danger }) => (
  <button
    onClick={onClick}
    className="w-full flex items-center gap-3 px-4 py-3.5 hover:bg-gray-50 active:bg-gray-100 transition-colors text-left"
  >
    <div className={`w-9 h-9 rounded-xl flex items-center justify-center flex-shrink-0 ${danger ? 'bg-red-50' : 'bg-gray-100'}`}>
      <Icon size={18} className={danger ? 'text-red-500' : 'text-gray-500'} />
    </div>
    <div className="flex-1 min-w-0">
      <p className={`text-sm font-medium ${danger ? 'text-red-500' : 'text-gray-800'}`}>{label}</p>
      {value && <p className="text-xs text-gray-400 mt-0.5 truncate">{value}</p>}
    </div>
    {badge && (
      <span className="bg-emerald-500 text-white text-[10px] px-2 py-0.5 rounded-full font-medium">
        {badge}
      </span>
    )}
    <ChevronRight size={16} className="text-gray-300 flex-shrink-0" />
  </button>
);

// ============================================================
// ProfilePage 主组件
// ============================================================
export default function ProfilePage() {
  const {
    userInfo, currentUser, getDayNutrition, userGoals,
    records, bodyInfo, favoriteRecipes, resetTodayRecords, showToast,
    checkInDays, selectedRecipe, setSelectedRecipe,
    logout, changePassword
  } = useMealStore();

  // 获取今日营养数据
  const todayDate = getBeijingDate();
  const nutrition = getDayNutrition(todayDate);
  const targets = userGoals;

  // 优先从 currentUser 读取，兜底用 userInfo
  const displayName = currentUser?.nickname || currentUser?.username || userInfo?.name || '用户';
  const displayAvatar = currentUser?.avatar || userInfo?.avatar;
  const displayAccountId = currentUser?.accountId || userInfo?.phone || '--';
  const displayGender = currentUser?.gender || '保密';

  const bmr = userInfo.weight && userInfo.height
    ? Math.round(10 * userInfo.weight + 6.25 * userInfo.height - 5 * 30 + 5)
    : 0;

  // 今日数据
  const todayData = records[todayDate] || { breakfast: [], lunch: [], afternoonTea: [], dinner: [] };
  const todayRecipeCount = Object.values(todayData).flat().length;

  // 弹窗状态
  const [showBodyInfo, setShowBodyInfo] = useState(false);
  const [showPersonalInfo, setShowPersonalInfo] = useState(false);
  const [showAccountSecurity, setShowAccountSecurity] = useState(false);
  const [showFavorites, setShowFavorites] = useState(false);
  const [showRecipeDetail, setShowRecipeDetail] = useState(false);

  const safeNutrition = nutrition || { calories: 0, carbs: 0, protein: 0, fat: 0, fiber: 0 };
  const safeTargets = targets || userGoals;

  const handleResetToday = () => {
    if (window.confirm('确定要清空今天已添加的所有食谱吗？该操作不可恢复。')) {
      resetTodayRecords();
      showToast('今日餐次已清空', 'success');
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 pb-6">
      {/* ========== 顶部 Header（动态渲染自 currentUser） ========== */}
      <div className="bg-white px-5 pt-10 pb-4 border-b border-gray-100">
        <div className="flex items-center gap-3">
          {/* 头像 — 来自 currentUser.avatar（兜底显示首字母） */}
          <div className="relative flex-shrink-0">
            {displayAvatar ? (
              <img
                src={displayAvatar}
                alt={displayName}
                className="w-16 h-16 rounded-full object-cover border-2 border-gray-200 shadow-sm"
                onError={(e) => {
                  e.currentTarget.style.display = 'none';
                  e.currentTarget.nextSibling && (e.currentTarget.nextSibling.style.display = 'flex');
                }}
              />
            ) : null}
            {/* 首字母兜底（displayAvatar 为空或加载失败时显示） */}
            <div
              className="w-16 h-16 rounded-full bg-emerald-100 border-2 border-gray-200 shadow-sm flex items-center justify-center text-emerald-600 font-bold text-lg"
              style={{ display: displayAvatar ? 'none' : 'flex' }}
            >
              {(displayName || 'U').charAt(0).toUpperCase()}
            </div>
            <div className="absolute -bottom-1 -right-1 w-6 h-6 bg-emerald-400 rounded-full border-2 border-white flex items-center justify-center">
              <div className="w-1.5 h-1.5 bg-white rounded-full" />
            </div>
          </div>

          {/* 用户信息 — 来自 currentUser */}
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-2">
              <h1 className="text-gray-900 text-xl font-bold truncate">{displayName}</h1>
              {/* 性别图标 */}
              <GenderBadge gender={displayGender} />
            </div>
            <div className="flex items-center gap-2 mt-1">
              <span className="bg-gray-100 text-gray-600 text-xs px-2 py-0.5 rounded-full font-medium">
                {userInfo.role || '个人版'}
              </span>
              <span className="text-gray-300 text-xs">ID: {displayAccountId}</span>
            </div>
            <div className="flex items-center gap-1.5 mt-1.5">
              <Award size={12} className="text-amber-500" />
              <span className="text-gray-500 text-xs">健康达人 · 已坚持 {checkInDays || 0} 天</span>
            </div>
          </div>

          <button
            onClick={() => setShowPersonalInfo(true)}
            className="bg-gray-100 rounded-xl px-3 py-2 flex items-center gap-1"
          >
            <Edit2 size={12} className="text-gray-500" />
            <span className="text-gray-500 text-xs font-medium">编辑</span>
          </button>
        </div>
      </div>

      <div className="max-w-md mx-auto px-4 space-y-3">
        {/* 今日数据卡片 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4 mt-4">
          <div className="grid grid-cols-3 gap-3">
            {[
              {
                label: '今日摄入',
                value: safeNutrition.calories,
                unit: 'kcal',
                sub: `目标 ${safeTargets.calories}`,
                accent: safeNutrition.calories > safeTargets.calories ? 'text-red-500' : 'text-emerald-600',
                bg: safeNutrition.calories > safeTargets.calories ? 'bg-red-50' : 'bg-emerald-50',
              },
              {
                label: '今日餐次',
                value: todayRecipeCount,
                unit: '餐',
                sub: '已安排',
                accent: 'text-blue-600',
                bg: 'bg-blue-50',
              },
              {
                label: '基础代谢',
                value: bmr,
                unit: 'kcal',
                sub: '估算值',
                accent: 'text-gray-700',
                bg: 'bg-gray-50',
              },
            ].map((item) => (
              <div key={item.label} className={`${item.bg} rounded-2xl p-3 text-center`}>
                <p className={`text-base font-bold ${item.accent}`}>
                  {item.value}
                  <span className="text-xs font-normal text-gray-400 ml-0.5">{item.unit}</span>
                </p>
                <p className="text-gray-500 text-[10px] mt-0.5">{item.label}</p>
                <p className="text-gray-400 text-[10px] mt-0.5">{item.sub}</p>
              </div>
            ))}
          </div>
        </div>

        {/* 身体信息卡片 */}
        <div
          onClick={() => setShowBodyInfo(true)}
          className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden cursor-pointer hover:bg-gray-50 active:bg-gray-100 transition-colors"
        >
          <div className="px-4 py-3 border-b border-gray-100 flex items-center gap-2">
            <div className="w-7 h-7 bg-emerald-100 rounded-lg flex items-center justify-center">
              <User size={14} className="text-emerald-600" />
            </div>
            <h2 className="font-semibold text-gray-800 text-sm">身体信息</h2>
            <span className="ml-auto text-xs text-emerald-600">点击编辑</span>
          </div>
          <div className="px-4 py-3 grid grid-cols-3 gap-3">
            {[
              { icon: Scale, label: '体重', value: `${userInfo.weight || '--'} kg`, sub: '当前' },
              { icon: Target, label: '目标摄入', value: `${safeTargets.calories} kcal`, sub: '每日' },
              { icon: Award, label: 'BMI估算', value: typeof bodyInfo?.bmi === 'number' ? bodyInfo.bmi.toFixed(1) : '--', sub: 'kg/m²' },
            ].map((item) => {
              const Icon = item.icon;
              return (
                <div key={item.label} className="bg-gray-50 rounded-xl p-3 text-center">
                  <div className="w-8 h-8 bg-white rounded-lg flex items-center justify-center mx-auto mb-1.5 shadow-sm">
                    <Icon size={14} className="text-emerald-500" />
                  </div>
                  <p className="text-sm font-bold text-gray-800">{item.value}</p>
                  <p className="text-[10px] text-gray-400">{item.sub}</p>
                  <p className="text-[10px] text-gray-500 mt-0.5">{item.label}</p>
                </div>
              );
            })}
          </div>
        </div>

        {/* 快捷操作 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
          <div className="px-4 py-3 border-b border-gray-100 flex items-center gap-2">
            <div className="w-7 h-7 bg-amber-100 rounded-lg flex items-center justify-center">
              <Star size={14} className="text-amber-600" />
            </div>
            <h2 className="font-semibold text-gray-800 text-sm">我的成就</h2>
          </div>
          <div className="px-4 py-3 flex gap-3">
            {[
              { emoji: '🏆', label: '连续7天', sub: '健康打卡' },
              { emoji: '🍱', label: '50道', sub: '食谱添加' },
              { emoji: '📊', label: '100%', sub: '目标达成' },
              { emoji: '⭐', label: 'Lv.5', sub: '健康等级' },
            ].map((item) => (
              <div key={item.label} className="flex-1 bg-gray-50 rounded-xl p-2.5 text-center">
                <div className="text-2xl mb-1">{item.emoji}</div>
                <p className="text-xs font-bold text-gray-700">{item.label}</p>
                <p className="text-[10px] text-gray-400">{item.sub}</p>
              </div>
            ))}
          </div>
        </div>

        {/* 设置列表 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden divide-y divide-gray-100">
          <div className="px-4 py-2.5 border-b border-gray-100 flex items-center gap-2">
            <div className="w-7 h-7 bg-gray-100 rounded-lg flex items-center justify-center">
              <Settings size={14} className="text-gray-500" />
            </div>
            <h2 className="font-semibold text-gray-800 text-sm">设置</h2>
          </div>
          <div className="p-1">
            <SettingItem
              icon={User}
              label="个人信息"
              value="修改头像、昵称、性别"
              onClick={() => setShowPersonalInfo(true)}
            />
            <SettingItem
              icon={Shield}
              label="账号安全"
              value="密码、绑定"
              onClick={() => setShowAccountSecurity(true)}
            />
            <SettingItem
              icon={Heart}
              label="我的收藏"
              value={`${favoriteRecipes.length} 个收藏`}
              onClick={() => setShowFavorites(true)}
            />
            <SettingItem
              icon={HelpCircle}
              label="帮助与反馈"
              value="常见问题"
              onClick={() => showToast('功能开发中', 'info')}
            />
            <SettingItem
              icon={Info}
              label="关于我们"
              value="版本 1.0.0"
              onClick={() => showToast('轻甜餐盒 v1.0.0', 'info')}
            />
          </div>
        </div>

        {/* 危险操作 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
          <div className="p-1">
            <SettingItem
              icon={LogOut}
              label="退出登录"
              danger
              onClick={() => {
                if (window.confirm('确定要退出登录吗？')) {
                  logout();
                  showToast('已退出登录', 'info');
                }
              }}
            />
          </div>
        </div>

        {/* 重置今日餐次 */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
          <div className="p-1">
            <SettingItem
              icon={Target}
              label="重置今日餐次"
              value="清空所有已添加的食谱"
              onClick={handleResetToday}
            />
          </div>
        </div>

        <div className="h-6" />
      </div>

      {/* 弹窗 */}
      <BodyInfoModal visible={showBodyInfo} onClose={() => setShowBodyInfo(false)} />
      <PersonalInfoModal visible={showPersonalInfo} onClose={() => setShowPersonalInfo(false)} />
      <AccountSecurityModal visible={showAccountSecurity} onClose={() => setShowAccountSecurity(false)} />
      <FavoritesModal
        visible={showFavorites}
        onClose={() => setShowFavorites(false)}
        onViewRecipe={() => setShowRecipeDetail(true)}
      />
      {showRecipeDetail && selectedRecipe && (
        <RecipeDetailModal
          recipe={selectedRecipe}
          onClose={() => setShowRecipeDetail(false)}
        />
      )}
    </div>
  );
}
