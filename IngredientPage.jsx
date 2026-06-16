import React, { useState, useRef, useEffect } from 'react';
import { X, Send, Sparkles, Loader2, Bot, User } from 'lucide-react';

/**
 * AI 控糖营养师聊天面板
 * 从底部弹出的优雅抽屉设计
 */
export default function AIChatModal({ onClose }) {
  // 聊天消息列表（初始欢迎语硬编码在前端）
  const [messages, setMessages] = useState([
    {
      id: 1,
      role: 'ai',
      content: '你好！我是你的 AI 控糖营养师 🌟\n\n今天吃了什么呢？可以告诉我你最近的饮食情况，我来帮你分析血糖友好的搭配方案～',
      timestamp: new Date(),
    },
  ]);

  // 输入框内容
  const [inputText, setInputText] = useState('');
  
  // 是否正在等待 AI 回复
  const [isTyping, setIsTyping] = useState(false);

  // 当前 AI 消息 ID（用于流式更新）
  const [currentAiMessageId, setCurrentAiMessageId] = useState(null);

  // 消息列表滚动引用
  const messagesEndRef = useRef(null);

  // 自动滚动到底部
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  // 清除对话历史
  const clearHistory = () => {
    setMessages([
      {
        id: Date.now(),
        role: 'ai',
        content: '你好！我是你的 AI 控糖营养师 🌟\n\n对话已清除，有什么想问的尽管说吧～',
        timestamp: new Date(),
      },
    ]);
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // ========== 流式请求核心方法 ==========
  /**
   * 发送消息并处理流式响应
   */
  const handleSend = async () => {
    console.log('按钮被点击了，准备发送请求');
    
    const trimmedText = inputText.trim();
    if (!trimmedText || isTyping) {
      console.log('发送被拦截:', trimmedText ? 'isTyping=true' : '输入为空');
      return;
    }

    // 1. 构建消息历史（用于发送给后端）
    const userMessage = {
      id: Date.now(),
      role: 'user',
      content: trimmedText,
      timestamp: new Date(),
    };
    
    const updatedMessages = [...messages, userMessage];
    setMessages(updatedMessages);
    setInputText('');
    setIsTyping(true);

    // 2. 创建 AI 消息占位（用于流式更新）
    const aiMessageId = Date.now() + 1;
    const aiMessage = {
      id: aiMessageId,
      role: 'ai',
      content: '',
      timestamp: new Date(),
    };
    
    setCurrentAiMessageId(aiMessageId);
    setMessages([...updatedMessages, aiMessage]);

    try {
      // 3. 准备请求体（只发送用户消息和AI回复，不发送欢迎语）
      // 过滤掉空内容的AI消息，只保留有效的对话历史
      const validMessages = updatedMessages
        .filter(msg => msg.content && msg.content.trim().length > 0)
        .map(msg => ({
          role: msg.role === 'ai' ? 'assistant' : msg.role,
          content: msg.content,
        }));
      
      const requestBody = {
        messages: validMessages,
      };

      // 4. 发起流式请求
      // 通过 Vite 代理转发到 Spring Boot (3002)
      const AI_API_URL = '/api/ai/chat';
      console.log('准备请求的完整URL是:', AI_API_URL);
      console.log('请求体:', JSON.stringify(requestBody, null, 2));
      
      const response = await fetch(AI_API_URL, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token') || ''}`,
        },
        body: JSON.stringify(requestBody),
      });

      if (!response.ok) {
        throw new Error(`请求失败: ${response.status}`);
      }

      // 5. 处理流式响应（鲁棒版：适配各种 SSE 格式）
      console.log('[AI] 开始读取流式响应...');
      const reader = response.body.getReader();
      const decoder = new TextDecoder('utf-8');
      let buffer = '';
      let fullContent = '';
      let chunkCount = 0;
      let parseSuccess = 0;
      let contentUpdate = 0;

      while (true) {
        const { done, value } = await reader.read();
        
        if (done) {
          console.log(`[AI] 流结束。收到chunk数: ${chunkCount}, 解析成功: ${parseSuccess}, content更新: ${contentUpdate}`);
          console.log('[AI] 最终内容长度:', fullContent.length);
          if (fullContent.length === 0 && buffer.length > 0) {
            console.log('[AI] buffer残留数据:', buffer);
          }
          
          // ========== 关键修复：将完整回复保存到消息历史 ==========
          // 否则下一轮对话时 AI 不知道之前的回复内容（复读机问题）
          if (fullContent.length > 0) {
            setMessages(prev => 
              prev.map(msg => 
                msg.id === aiMessageId 
                  ? { ...msg, content: fullContent }
                  : msg
              )
            );
          }
          
          setIsTyping(false);
          setCurrentAiMessageId(null);
          break;
        }

        // 解码 chunk
        const chunk = decoder.decode(value, { stream: true });
        chunkCount++;
        buffer += chunk;

        console.log('[AI] Chunk #' + chunkCount + ' (长度=' + chunk.length + '):', chunk.substring(0, 300));

        // ========== 尝试多种方式解析 buffer ==========
        
        // 方式1: 如果包含换行符，按行分割处理
        if (buffer.includes('\n')) {
          const lines = buffer.split('\n');
          buffer = lines.pop() || ''; // 保留最后一行（可能不完整）

          for (const rawLine of lines) {
            processLine(rawLine.trim());
          }
        }
        // 方式2: 如果没有换行符，尝试直接解析整个 buffer
        else {
          const trimmed = buffer.trim();
          // 如果看起来像完整的 JSON 对象，尝试解析
          if (trimmed.startsWith('{') && trimmed.endsWith('}')) {
            try {
              const data = JSON.parse(trimmed);
              buffer = '';
              processData(data);
            } catch (e) {
              // JSON 不完整，等待更多数据
              console.log('[AI] JSON不完整，等待更多数据...');
            }
          }
          // 如果是 SSE 格式 (data: 开头)
          else if (trimmed.startsWith('data:')) {
            try {
              const jsonStr = trimmed.slice(5).trim();
              if (jsonStr !== '[DONE]') {
                const data = JSON.parse(jsonStr);
                buffer = '';
                processData(data);
              } else {
                buffer = '';
              }
            } catch (e) {
              console.log('[AI] SSE JSON解析失败，等待更多数据...');
            }
          }
        }
      }

      // ========== 行处理函数 ==========
      function processLine(line) {
        if (!line) return;

        // 跳过注释行
        if (line.startsWith(':')) return;

        let jsonStr = line;
        
        // 处理 SSE 格式: data: {...}
        if (line.startsWith('data:')) {
          jsonStr = line.slice(5).trim();
        }

        // 跳过 [DONE] 标记
        if (jsonStr === '[DONE]') {
          console.log('[AI] 收到完成标记');
          setIsTyping(false);
          setCurrentAiMessageId(null);
          return;
        }

        // 解析 JSON
        try {
          const data = JSON.parse(jsonStr);
          parseSuccess++;
          console.log('[AI] 解析成功 #' + parseSuccess + ':', JSON.stringify(data).substring(0, 100));
          processData(data);
        } catch (e) {
          // JSON 不完整（非单行格式），尝试在整个 buffer 中查找完整的 JSON 对象
          console.log('[AI] 单行解析失败，尝试扫描 buffer...');
          scanForJsonObjects(buffer);
        }
      }

      // ========== 从 buffer 中扫描完整 JSON 对象 ==========
      function scanForJsonObjects(text) {
        // 使用正则查找所有 {...} 模式
        const jsonRegex = /\{[^{}]*\}/g;
        let match;
        let found = false;

        while ((match = jsonRegex.exec(text)) !== null) {
          try {
            const data = JSON.parse(match[0]);
            parseSuccess++;
            found = true;
            processData(data);
          } catch (e) {
            // 单个对象解析失败，忽略
          }
        }

        if (!found) {
          console.log('[AI] 未找到有效 JSON 对象，buffer 可能是片段');
        }
      }

      // ========== 从解析后的数据中提取 content ==========
      function processData(data) {
        let content = null;

        // 调试：打印完整的data结构
        console.log('[AI] 解析到的数据结构:', JSON.stringify(data, null, 2));

        // SiliconFlow/Qwen 流式格式: choices[0].delta.content
        if (data?.choices?.[0]?.delta?.content) {
          content = data.choices[0].delta.content;
          console.log('[AI] 匹配到 SiliconFlow/OpenAI 流式格式');
        }
        // SiliconFlow 思考过程（忽略）
        else if (data?.choices?.[0]?.delta?.reasoning_content) {
          const reasoning = data.choices[0].delta.reasoning_content;
          console.log('[AI] 过滤思考过程 (' + reasoning.length + '字符):', reasoning.substring(0, 80) + '...');
        }
        // 标准 OpenAI 格式: choices[0].message.content (非流式)
        else if (data?.choices?.[0]?.message?.content) {
          content = data.choices[0].message.content;
          console.log('[AI] 匹配到非流式格式');
        }
        // 直接 content 字段
        else if (data?.content) {
          content = data.content;
          console.log('[AI] 匹配到直接 content 字段');
        }
        // 检查是否有错误
        else if (data?.error) {
          console.error('[AI] API返回错误:', data.error);
          content = '抱歉，AI服务遇到了问题：' + (typeof data.error === 'string' ? data.error : JSON.stringify(data.error));
        }
        // 检查 choices 数组是否为空
        else if (data?.choices && data.choices.length === 0) {
          console.log('[AI] choices 数组为空，可能是结束信号');
        }
        // 如果没有任何匹配，记录调试信息
        else {
          console.log('[AI] 未匹配到任何已知格式，data结构:', JSON.stringify(data));
        }

        // ========== 只有有效 content 才更新 UI ==========
        if (content && typeof content === 'string' && content.length > 0) {
          contentUpdate++;
          fullContent += content;
          
          console.log(`[AI] ✅ content更新 #${contentUpdate} (${content.length}字符) 总长度: ${fullContent.length}`);
          
          setMessages(prev => 
            prev.map(msg => 
              msg.id === aiMessageId 
                ? { ...msg, content: fullContent }
                : msg
            )
          );
        }
      }

    } catch (error) {
      console.error('========== AI 请求失败 ==========');
      console.error('错误类型:', error.name);
      console.error('错误信息:', error.message);
      console.error('完整错误对象:', error);
      console.error('错误堆栈:', error.stack);
      console.error('===================================');
      
      // 更新 AI 消息为错误提示
      setMessages(prev => 
        prev.map(msg => 
          msg.id === aiMessageId 
            ? { ...msg, content: '抱歉，连接失败了，请稍后重试 😢\n\n如果问题持续存在，请检查网络或联系管理员。' }
            : msg
        )
      );
    } finally {
      setIsTyping(false);
      setCurrentAiMessageId(null);
    }
  };

  // 处理回车发送
  const handleKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  // 格式化时间
  const formatTime = (date) => {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  };

  return (
    <>
      {/* 最外层容器 - 固定定位占满全屏，z-index 最高 */}
      <div className="fixed inset-0 z-[100] flex flex-col">
        
        {/* 半透明遮罩（点击关闭） */}
        <div 
          className="absolute inset-0 bg-black/40 backdrop-blur-sm transition-opacity duration-300"
          onClick={onClose}
        />
        
        {/* 聊天抽屉主体 */}
        <div className="relative mt-auto bg-white rounded-t-3xl shadow-2xl max-h-[85vh] flex flex-col overflow-hidden animate-slide-up">
          
          {/* 顶部 Header */}
          <div className="flex items-center justify-between px-5 py-4 border-b border-gray-100 bg-gradient-to-r from-emerald-500 to-teal-500 flex-shrink-0">
            <div className="flex items-center gap-3">
              {/* AI 图标 */}
              <div className="w-10 h-10 rounded-full bg-white/20 flex items-center justify-center">
                <Sparkles size={20} className="text-white" />
              </div>
              <div>
                <h2 className="text-white font-bold text-lg">AI 控糖营养师</h2>
                <p className="text-white/80 text-xs">随时为你解答健康问题</p>
              </div>
            </div>
            
            {/* 清除历史按钮 */}
            <button
              onClick={clearHistory}
              className="w-9 h-9 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center transition-colors duration-200"
              title="清除对话"
            >
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className="text-white">
                <path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/>
              </svg>
            </button>
            
            {/* 关闭按钮 */}
            <button
              onClick={onClose}
              className="w-9 h-9 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center transition-colors duration-200"
            >
              <X size={20} className="text-white" />
            </button>
          </div>

          {/* 消息列表区域 */}
          <div className="flex-1 overflow-y-auto px-4 py-4 space-y-4 scrollbar-hide min-h-0">
            {messages.map((msg) => (
              <div
                key={msg.id}
                className={`flex gap-2.5 ${msg.role === 'user' ? 'flex-row-reverse' : 'flex-row'}`}
              >
                {/* 头像 */}
                <div className={`flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center ${
                  msg.role === 'ai' 
                    ? 'bg-gradient-to-br from-emerald-400 to-teal-500' 
                    : 'bg-gray-200'
                }`}>
                  {msg.role === 'ai' ? (
                    <Bot size={16} className="text-white" />
                  ) : (
                    <User size={16} className="text-gray-500" />
                  )}
                </div>

                {/* 消息气泡 */}
                <div className={`max-w-[75%] ${msg.role === 'user' ? 'items-end' : 'items-start'} flex flex-col`}>
                  <div
                    className={`px-4 py-3 rounded-2xl ${
                      msg.role === 'ai'
                        ? 'bg-gray-100 text-gray-800 rounded-tl-sm'
                        : 'bg-gradient-to-r from-emerald-500 to-teal-500 text-white rounded-tr-sm'
                    }`}
                  >
                    <p className="text-sm leading-relaxed whitespace-pre-line">
                      {msg.content}
                    </p>
                  </div>
                  <span className="text-xs text-gray-400 mt-1 px-1">
                    {formatTime(msg.timestamp)}
                  </span>
                </div>
              </div>
            ))}

            {/* AI 正在输入的提示 */}
            {isTyping && (
              <div className="flex gap-2.5 flex-row">
                <div className="w-8 h-8 rounded-full bg-gradient-to-br from-emerald-400 to-teal-500 flex items-center justify-center flex-shrink-0">
                  <Bot size={16} className="text-white" />
                </div>
                <div className="bg-gray-100 px-4 py-3 rounded-2xl rounded-tl-sm">
                  <div className="flex gap-1">
                    <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0ms' }} />
                    <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '150ms' }} />
                    <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '300ms' }} />
                  </div>
                </div>
              </div>
            )}

            {/* 滚动锚点 */}
            <div ref={messagesEndRef} />
          </div>

          {/* 输入区域 - 确保不被遮挡 */}
          <div className="border-t border-gray-100 px-4 py-3 bg-white flex-shrink-0">
            <div className="flex items-end gap-3">
              {/* 输入框 */}
              <div className="flex-1 relative">
                <textarea
                  value={inputText}
                  onChange={(e) => setInputText(e.target.value)}
                  onKeyPress={handleKeyPress}
                  placeholder="问我任何关于控糖饮食的问题..."
                  rows={1}
                  className="w-full px-4 py-3 bg-gray-100 rounded-2xl text-sm text-gray-800 placeholder-gray-400 resize-none focus:outline-none focus:ring-2 focus:ring-emerald-500/50 transition-all duration-200"
                  style={{ maxHeight: '100px' }}
                />
              </div>
              
              {/* 发送按钮 */}
              <button
                onClick={handleSend}
                disabled={!inputText.trim() || isTyping}
                className={`w-11 h-11 rounded-2xl flex items-center justify-center transition-all duration-200 ${
                  inputText.trim() && !isTyping
                    ? 'bg-gradient-to-r from-emerald-500 to-teal-500 shadow-lg hover:shadow-xl active:scale-95'
                    : 'bg-gray-200 cursor-not-allowed'
                }`}
              >
                {isTyping ? (
                  <Loader2 size={20} className="text-white animate-spin" />
                ) : (
                  <Send size={20} className={inputText.trim() ? 'text-white' : 'text-gray-400'} />
                )}
              </button>
            </div>
            
            {/* 底部提示 */}
            <p className="text-center text-xs text-gray-400 mt-2">
              AI 建议仅供参考，如有健康问题请咨询专业医生
            </p>
          </div>
        </div>
      </div>

      {/* 动画样式 */}
      <style>{`
        @keyframes slide-up {
          from {
            transform: translateY(100%);
            opacity: 0;
          }
          to {
            transform: translateY(0);
            opacity: 1;
          }
        }
        .animate-slide-up {
          animation: slide-up 0.3s ease-out;
        }
        
        /* 隐藏滚动条但保留功能 */
        .scrollbar-hide::-webkit-scrollbar {
          display: none;
        }
        .scrollbar-hide {
          -ms-overflow-style: none;
          scrollbar-width: none;
        }
      `}</style>
    </>
  );
}
