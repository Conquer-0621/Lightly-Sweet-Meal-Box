import React, { useState, useRef } from 'react';
import { Eye, EyeOff } from 'lucide-react';
import useMealStore from '../../store/useMealStore';

/**
 * 登录/注册页（完整版）
 * - Logo 使用 /logo.png（绿色食盒图标，需将 logo 图片放入 public/ 目录）
 * - 注册模式含：Q版预设头像 + 本地上传 + 昵称 + 性别选择
 * - 登录/注册统一入口，数据闭环写入 currentUser
 */
export default function AuthPage() {
  const { login, register, showToast } = useMealStore();

  // 模式切换
  const [isLoginMode, setIsLoginMode] = useState(true);

  // 表单数据
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  // 注册专属字段
  const [nickname, setNickname] = useState('');
  const [gender, setGender] = useState('保密');
  const [avatar, setAvatar] = useState(''); // 头像 URL

  // 密码可见性
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);

  // 加载状态
  const [isLoading, setIsLoading] = useState(false);

  // Q版预设头像（来自 DiceBear API）
  const presetAvatars = [
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star1',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star2',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star3',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star4',
    'https://api.dicebear.com/7.x/miniavs/svg?seed=star5',
  ];

  // 本地上传头像（转为 Blob URL）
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

  // 切换模式时清空表单
  const handleModeSwitch = () => {
    setIsLoginMode(!isLoginMode);
    setUsername('');
    setPassword('');
    setConfirmPassword('');
    setNickname('');
    setGender('保密');
    setAvatar('');
  };

  // ========== 提交处理（登录/注册统一入口 - 本地存储版）==========
  const handleSubmit = async () => {
    // 校验1：账号
    if (!username || !username.trim()) {
      showToast('请输入账号', 'error');
      return;
    }

    // 校验2：密码
    if (!password) {
      showToast('请输入密码', 'error');
      return;
    }

    // 校验3：注册模式下确认密码
    if (!isLoginMode) {
      if (!confirmPassword) {
        showToast('请再次输入密码', 'error');
        return;
      }
      if (password !== confirmPassword) {
        showToast('两次密码输入不一致', 'error');
        return;
      }
    }

    setIsLoading(true);

    try {
      let result;
      if (isLoginMode) {
        result = await login(username.trim(), password);
      } else {
        result = await register({
          username: username.trim(),
          password,
          nickname,
          gender,
          avatar,
        });
      }

      setIsLoading(false);

      if (result.success) {
        showToast(result.message, 'success');
      } else {
        showToast(result.message, 'error');
      }
    } catch (error) {
      setIsLoading(false);
      showToast('系统错误：' + (error.message || '未知错误'), 'error');
    }
  };

  // 性别选项配置
  const genderOptions = [
    { value: '男', label: '男', color: 'blue', bg: 'bg-blue-50', activeBg: 'bg-blue-500', activeText: 'text-white', textColor: 'text-blue-600' },
    { value: '女', label: '女', color: 'pink', bg: 'bg-pink-50', activeBg: 'bg-pink-500', activeText: 'text-white', textColor: 'text-pink-600' },
    { value: '保密', label: '保密', color: 'gray', bg: 'bg-gray-50', activeBg: 'bg-gray-500', activeText: 'text-white', textColor: 'text-gray-600' },
  ];

  return (
    <div className="min-h-screen bg-white flex flex-col">
      {/* 顶部留白 + Logo 区域 */}
      <div className="flex-1 flex flex-col items-center justify-start pt-16 px-6">

        {/* App Logo */}
        <img 
          src="/logo.png" 
          alt="轻糖食匣" 
          className="w-20 h-20 rounded-3xl object-cover shadow-lg shadow-emerald-200/50 mb-6"
        />

        {/* App 名称 */}
        <h1 className="text-2xl font-bold text-gray-900 tracking-tight">轻糖食匣</h1>
        <p className="text-gray-400 text-sm mt-1">科学配餐，健康轻生活</p>

        {/* 模式切换标签 */}
        <div className="mt-10 w-full max-w-sm">
          <div className="bg-gray-100 p-1 rounded-xl flex">
            <button
              onClick={() => isLoginMode || handleModeSwitch()}
              className={`flex-1 py-2.5 rounded-lg text-sm font-medium transition-all duration-200 ${
                isLoginMode
                  ? 'bg-white text-gray-900 shadow-sm'
                  : 'text-gray-400 hover:text-gray-600'
              }`}
            >
              登录
            </button>
            <button
              onClick={() => !isLoginMode || handleModeSwitch()}
              className={`flex-1 py-2.5 rounded-lg text-sm font-medium transition-all duration-200 ${
                !isLoginMode
                  ? 'bg-white text-gray-900 shadow-sm'
                  : 'text-gray-400 hover:text-gray-600'
              }`}
            >
              注册
            </button>
          </div>
        </div>

        {/* 表单区域 */}
        <div className="mt-6 w-full max-w-sm space-y-4">

          {/* ========== 注册专属：头像设置 + 昵称 + 性别 ========== */}
          {!isLoginMode && (
            <div className="animate-fade-in space-y-4">
              {/* 头像设置区 */}
              <div>
                <label className="block text-sm font-medium text-gray-600 mb-2 text-center">设置头像</label>
                <div className="flex flex-col items-center gap-3">
                  {/* 当前选中头像预览 */}
                  <div
                    className="w-20 h-20 rounded-full overflow-hidden border-2 border-emerald-200 shadow-sm cursor-pointer bg-gray-50 flex items-center justify-center"
                    onClick={() => fileInputRef.current?.click()}
                  >
                    {avatar ? (
                      <img src={avatar} alt="当前头像" className="w-full h-full object-cover" />
                    ) : (
                      <span className="text-gray-300 text-3xl">+</span>
                    )}
                  </div>

                  {/* Q版预设头像列表 */}
                  <div className="flex gap-2 flex-wrap justify-center">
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

                  {/* 本地上传按钮 */}
                  <button
                    type="button"
                    onClick={() => fileInputRef.current?.click()}
                    className="text-xs text-emerald-500 hover:text-emerald-600 transition-colors"
                  >
                    + 上传本地头像
                  </button>
                  <input
                    ref={fileInputRef}
                    type="file"
                    accept="image/*"
                    className="hidden"
                    onChange={handleAvatarUpload}
                  />
                </div>
              </div>

              {/* 昵称输入框 */}
              <div>
                <label className="block text-sm font-medium text-gray-600 mb-2">昵称</label>
                <input
                  type="text"
                  value={nickname}
                  onChange={(e) => setNickname(e.target.value)}
                  placeholder="请输入昵称（选填）"
                  maxLength={20}
                  className="w-full px-4 py-3.5 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 text-base focus:outline-none focus:ring-2 focus:ring-emerald-400 focus:border-transparent transition-all"
                />
              </div>

              {/* 性别选择器 */}
              <div>
                <label className="block text-sm font-medium text-gray-600 mb-2">性别</label>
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
            </div>
          )}

          {/* ========== 账号/手机号 ========== */}
          <div>
            <label className="block text-sm font-medium text-gray-600 mb-2">
              {/^1[3-9]/.test(username) ? '手机号' : '账号'}
            </label>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="请输入邮箱"
              className="w-full px-4 py-3.5 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 text-base focus:outline-none focus:ring-2 focus:ring-emerald-400 focus:border-transparent transition-all"
              autoComplete="email"
            />
          </div>

          {/* ========== 密码 ========== */}
          <div>
            <label className="block text-sm font-medium text-gray-600 mb-2">密码</label>
            <div className="relative">
              <input
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="请输入密码"
                className="w-full px-4 py-3.5 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 text-base focus:outline-none focus:ring-2 focus:ring-emerald-400 focus:border-transparent transition-all pr-12"
                autoComplete={isLoginMode ? 'current-password' : 'new-password'}
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 p-1"
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          {/* ========== 确认密码（仅注册） ========== */}
          {!isLoginMode && (
            <div className="animate-fade-in">
              <label className="block text-sm font-medium text-gray-600 mb-2">确认密码</label>
              <div className="relative">
                <input
                  type={showConfirm ? 'text' : 'password'}
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  placeholder="请再次输入密码"
                  className="w-full px-4 py-3.5 bg-gray-50 border border-gray-200 rounded-xl text-gray-800 text-base focus:outline-none focus:ring-2 focus:ring-emerald-400 focus:border-transparent transition-all pr-12"
                  autoComplete="new-password"
                />
                <button
                  type="button"
                  onClick={() => setShowConfirm(!showConfirm)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 p-1"
                >
                  {showConfirm ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
              </div>
            </div>
          )}

          {/* ========== 忘记密码（仅登录） ========== */}
          {isLoginMode && (
            <div className="flex justify-end -mt-1">
              <button
                type="button"
                className="text-sm text-gray-400 hover:text-emerald-600 transition-colors"
                onClick={() => showToast('请联系客服重置密码', 'info')}
              >
                忘记密码？
              </button>
            </div>
          )}

          {/* ========== 主操作按钮 ========== */}
          <button
            onClick={handleSubmit}
            disabled={isLoading}
            className={`w-full py-4 mt-2 rounded-xl font-bold text-base text-white shadow-lg transition-all duration-200 active:scale-[0.98] ${
              isLoading
                ? 'bg-gray-300 cursor-not-allowed shadow-none'
                : 'bg-gradient-to-r from-emerald-500 to-teal-500 hover:shadow-emerald-200/50 active:shadow-none'
            }`}
          >
            {isLoading ? (
              <span className="flex items-center justify-center gap-2">
                <svg className="animate-spin h-5 w-5 text-white/70" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
                  <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                </svg>
                处理中...
              </span>
            ) : (
              isLoginMode ? '登录' : '注册'
            )}
          </button>
        </div>

        {/* 底部协议提示 */}
        <p className="mt-8 text-xs text-gray-300 text-center px-4">
          登录即表示同意{' '}
          <button
            type="button"
            className="text-emerald-500 hover:underline"
            onClick={() => showToast('用户协议页面开发中', 'info')}
          >
            《用户协议》
          </button>
          {' '}和{' '}
          <button
            type="button"
            className="text-emerald-500 hover:underline"
            onClick={() => showToast('隐私政策页面开发中', 'info')}
          >
            《隐私政策》
          </button>
        </p>
      </div>

      {/* 底部装饰 */}
      <div className="py-8 text-center">
        <p className="text-xs text-gray-300">轻糖食匣 v1.0.0</p>
      </div>

      {/* 动画样式 */}
      <style>{`
        @keyframes fade-in {
          from { opacity: 0; transform: translateY(-8px); }
          to { opacity: 1; transform: translateY(0); }
        }
        .animate-fade-in {
          animation: fade-in 0.2s ease-out;
        }
      `}</style>
    </div>
  );
}
