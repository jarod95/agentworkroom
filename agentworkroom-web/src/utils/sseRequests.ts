import { bus } from '@/utils/bus'
import { fetchEventSource } from '@microsoft/fetch-event-source';

interface SSE {
  type: string;
  id: number;
  key: number;
  url: string;
  thinking: string;
  tools: string;
  message: string;
  error: string;

}

const sseRequests = {
  sseMap: new Map<string,boolean>(),
  isSending(type:string, id:number) {
    return this.sseMap.get(type+id)
  },
  request(type:string, id:number, key:number, url:string) {
    url = url || '/api/agent-chat-content/reply/'+key
    const sse:SSE = {
      type,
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
          bus.emit(sse.type+":end", sse)
          throw new Error(`连接失败: ${response.status}`);
        }
        this.sseMap.set(sse.type+sse.id,true)
        console.log('SSE 连接已建立');
      },
      onmessage: (event) => {
        // console.log('收到消息:', event.data);
        // 处理流式数据，如 AI 逐字输出
        bus.emit(sse.type+":message:"+sse.id,event)
      },
      onclose: () => {
        console.log('连接已关闭');
        this.sseMap.delete(sse.type+sse.id)
        setTimeout(() => {
          bus.emit(sse.type+":end", sse)
        }, 600)
      },
      onerror: (err) => {
        console.error('连接错误:', err);
        //throw err; // 抛出错误可阻止自动重连
      }
    });
  },

}

export default sseRequests
