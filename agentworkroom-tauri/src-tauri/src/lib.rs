// Learn more about Tauri commands at https://tauri.app/develop/calling-rust/
use std::process::{Child, Command, Stdio};
use std::sync::Mutex;
use tauri::{AppHandle, Manager, RunEvent, State};

/// Java 服务进程管理（用于在应用退出时自动清理 Java 进程）
struct JavaServer {
    child: Mutex<Option<Child>>,
}

impl Drop for JavaServer {
    fn drop(&mut self) {
        if let Ok(mut guard) = self.child.lock() {
            if let Some(mut child) = guard.take() {
                let _ = child.kill();
            }
        }
    }
}

fn strip_unc_long_path(p: &std::path::Path) -> std::path::PathBuf {
    let s = p.to_string_lossy();
    if let Some(rest) = s.strip_prefix(r"\\?\") {
        std::path::PathBuf::from(rest)
    } else {
        p.to_path_buf()
    }
}

#[tauri::command]
fn start_java_server(state: State<'_, JavaServer>, app: AppHandle) -> Result<String, String> {
    let mut child = state.child.lock().map_err(|e| e.to_string())?;

    if child.is_some() {
        return Ok("Java server already running".into());
    }

    // 开发环境读源码resources，打包后走tauri资源目录
    let resource_dir = if cfg!(dev) {
        std::path::PathBuf::from(env!("CARGO_MANIFEST_DIR")).join("resources")
    } else {
        app
            .path()
            .resolve("resources", tauri::path::BaseDirectory::Resource)
            .map_err(|e| format!("Failed to resolve resources dir: {}", e))?
    };
	let resource_dir = strip_unc_long_path(&resource_dir);
	
    println!("resource_dir = {:?}", resource_dir);

    let java_exe = resource_dir.join("jre").join("bin").join("javaw.exe");

    let app_jar = resource_dir.join("app.jar");

    println!("java_exe = {:?}", java_exe);
    println!("app_jar = {:?}", app_jar);
    println!("java exists: {}", java_exe.exists());
    println!("jar exists: {}", app_jar.exists());

    if !java_exe.exists() {
        return Err(format!("Java executable not found: {:?}", java_exe));
    }
    if !app_jar.exists() {
        return Err(format!("app.jar not found: {:?}", app_jar));
    }

    // inherit：Java输出直接打印到终端，方便排查
    let child_process = Command::new(&java_exe)
        .arg("-jar")
		.arg(&app_jar)
        .current_dir(&resource_dir)
        .stdout(Stdio::inherit())
        .stderr(Stdio::inherit())
        .spawn()
        .map_err(|e| format!("Failed to spawn java: {}", e))?;

    *child = Some(child_process);
    Ok("Java server started".into())
}


/// 停止 Java 服务
#[tauri::command]
fn stop_java_server(state: State<'_, JavaServer>) -> Result<String, String> {
    let mut child = state.child.lock().map_err(|e| e.to_string())?;
    if let Some(mut c) = child.take() {
        c.kill().map_err(|e| e.to_string())?;
        Ok("Java server stopped".into())
    } else {
        Ok("Java server not running".into())
    }
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    let builder = tauri::Builder::default()
        .plugin(tauri_plugin_opener::init())
        // ========== 单实例插件 ==========
        .plugin(tauri_plugin_single_instance::init(|app, _args, _cwd| {
            if let Some(w) = app.get_webview_window("main") {
                let _ = w.show();
                let _ = w.set_focus();
            }
            println!("检测到已有程序运行，新实例退出");
        }))
        .manage(JavaServer {
            child: Mutex::new(None),
        })
        .setup(|app| {
            // App 启动时自动启动 Java 服务
            let handle = app.handle().clone();
            tauri::async_runtime::spawn(async move {
                let handle2 = handle.clone();
                let state: State<JavaServer> = handle.state();
                match start_java_server(state, handle2) {
                    Ok(msg) => println!("Auto start java: {}", msg),
                    Err(e) => eprintln!("Auto start java failed: {}", e),
                }
            });
            Ok(())
        })
        .invoke_handler(tauri::generate_handler![
            start_java_server,
            stop_java_server
        ]);

    // Tauri2 使用 run_return + event loop 监听退出事件
    let app = builder.build(tauri::generate_context!()).expect("error while building tauri application");

    app.run_return(|_app, event| {
        if let RunEvent::Exit = event {
            println!("App 收到退出事件，停止Java服务");
            let state: State<JavaServer> = _app.state();
            let _ = stop_java_server(state);
        }
    });
}
