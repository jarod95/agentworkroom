<script setup lang="ts">
import { onMounted } from 'vue'

const checkUrl = 'http://localhost:12888'
let timer: number | undefined = undefined

const checkService = async () => {
  try {
    // 发送HEAD请求检测服务是否就绪
    const res = await fetch(checkUrl, {
      method: 'HEAD',
      signal: AbortSignal.timeout(2000)
    })
    if (res.ok) {
      // 服务通了，跳转
	  clearInterval(timer)
      window.location.href = checkUrl
    }
  } catch (err) {
    // 连接失败，什么都不做，继续轮询
    console.log('服务未就绪，继续等待...')
  }
}

onMounted(() => {
  // 每1000ms检测一次
  timer = setInterval(checkService, 3000)
})
</script>

<template>
  <div class="container">
          <div class="spinner"></div>
          <div class="loading-text">正在启动服务，请稍候...</div>
      </div>
</template>
<style>
body {
            margin: 0;
            padding: 0;
            height: 100vh;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            background-color: #f0f7f4; /* 极淡的墨绿背景 */
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            overflow: hidden;
        }

        .container {
            text-align: center;
        }

        /* 墨绿色旋转圆环 */
        .spinner {
            width: 60px;
            height: 60px;
            border: 5px solid #e0ece4; /* 浅墨绿轨道 */
            border-top: 5px solid #2e5a46; /* 墨绿色 */
            border-radius: 50%;
            animation: spin 1s linear infinite;
            margin: 0 auto 20px auto;
        }

        /* 文字样式 */
        .loading-text {
            color: #1b3a2d; /* 深墨绿文字 */
            font-size: 18px;
            font-weight: 500;
            letter-spacing: 1px;
            animation: pulse 1.5s ease-in-out infinite;
        }

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        @keyframes pulse {
            0% { opacity: 0.6; }
            50% { opacity: 1; }
            100% { opacity: 0.6; }
        }

</style>