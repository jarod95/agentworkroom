export function playChime() {
  // 1. 创建音频上下文 (兼容处理)
  const AudioContext = window.AudioContext || window.webkitAudioContext;
  if (!AudioContext) {
    console.warn("当前浏览器不支持 Web Audio API");
    return;
  }

  const ctx = new AudioContext();

  // 2. 定义音效参数
  const now = ctx.currentTime;
  const duration = 6; // 总时长 6 秒

  // 短信音通常由两个短促的高频音组成，这里我们让它们在3秒内循环几次，或者响一次长音
  // 为了符合“短信提示”的听感，我们采用“滴-嘟”两声，然后留白，或者循环播放直到3秒结束
  // 这里采用更常见的：在3秒内，每隔0.8秒响一次“滴-嘟”，共响3组，最后留一点余量

  const beepDuration = 0.15; // 每个单音持续时间
  const interval = 0.8;      // 每组提示音的间隔

  // 频率设置：高音“滴”和低音“嘟”
  const freqHigh = 1200;
  const freqLow = 800;

  // 音量设置：0.5 - 0.8 之间通常被认为比较响亮且不刺耳
  const volume = 1.2;

  // 3. 调度播放逻辑
  // 我们在 3 秒内安排 3 次“滴-嘟”声
  for (let i = 0; i < 6; i++) {
    const startTime = now + (i * interval);

    // --- 播放第一个音“滴” (高音) ---
    const osc1 = ctx.createOscillator();
    const gain1 = ctx.createGain();

    osc1.type = 'sine'; // 正弦波，声音纯净
    osc1.frequency.value = freqHigh;

    osc1.connect(gain1);
    gain1.connect(ctx.destination);

    // 包络控制：避免爆音，快速起音，快速淡出
    gain1.gain.setValueAtTime(0, startTime);
    gain1.gain.linearRampToValueAtTime(volume, startTime + 0.01);
    gain1.gain.exponentialRampToValueAtTime(0.001, startTime + beepDuration);

    osc1.start(startTime);
    osc1.stop(startTime + beepDuration + 0.1); // 稍微多停一点时间确保释放

    // --- 播放第二个音“嘟” (低音)，紧接在高音之后 ---
    const osc2 = ctx.createOscillator();
    const gain2 = ctx.createGain();

    osc2.type = 'sine';
    osc2.frequency.value = freqLow;

    osc2.connect(gain2);
    gain2.connect(ctx.destination);

    const secondBeepStart = startTime + 0.2; // 第二个音比第一个晚0.2秒

    gain2.gain.setValueAtTime(0, secondBeepStart);
    gain2.gain.linearRampToValueAtTime(volume, secondBeepStart + 0.01);
    gain2.gain.exponentialRampToValueAtTime(0.001, secondBeepStart + beepDuration);

    osc2.start(secondBeepStart);
    osc2.stop(secondBeepStart + beepDuration + 0.1);
  }

  // 4. 资源清理
  // 3秒后关闭上下文，释放内存
  setTimeout(() => {
    ctx.close().then(() => {
      console.log("音频上下文已关闭");
    });
  }, duration * 1000);
}
