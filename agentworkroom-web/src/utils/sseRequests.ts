import { bus } from '@/utils/bus'
import { fetchEventSource } from '@microsoft/fetch-event-source';

interface SSE {
  id: number;
  key: number;
  url: string;
  thinking: string;
  tools: string;
  message: string;
  error: string;
}

const sseRequests = {
  request(id:number, key:number, url:string) {
    url = url || '/api/agent-chat-content/reply/'+key
    const sse:SSE = {
      id,
      key,
      url,
      thinking: '',
      tools: '',
      message: '',
      error: ''
    }
    fetchEventSource(sse.url, {
      method: 'GET',
      openWhenHidden: true, // 页面隐藏时连接
      onopen: (response) => {
        if (!response.ok) {
          throw new Error(`连接失败: ${response.status}`);
        }
        console.log('SSE 连接已建立');
      },
      onmessage: (event) => {
        // console.log('收到消息:', event.data);
        // 处理流式数据，如 AI 逐字输出
        bus.emit("agent-chat:message:"+sse.id,event)
      },
      onclose: () => {
        console.log('连接已关闭');
        setTimeout(() => {
          bus.emit("agent-chat:end", sse)
        }, 1000)
      },
      onerror: (err) => {
        console.error('连接错误:', err);
        //throw err; // 抛出错误可阻止自动重连
      }
    });
  },

}

export default sseRequests
