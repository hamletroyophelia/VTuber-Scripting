use crate::{
    session::{Action, Engine},
    sources::transport::Http,
};
use jni::{
    objects::{JObject, JString},
    sys::{jboolean, jlong, jstring},
    JNIEnv,
};
use std::{
    panic::{catch_unwind, AssertUnwindSafe},
    path::Path,
    sync::OnceLock,
};

static ENGINE: OnceLock<Engine<Http>> = OnceLock::new();
const ERROR: &str = r#"{"message":"本地引擎发生错误，请重新打开应用","fatal":true}"#;

#[no_mangle]
pub extern "system" fn Java_dev_roy_vtuber_NativeBridge_dispatch(
    mut env: JNIEnv<'_>,
    _receiver: JObject<'_>,
    path: JString<'_>,
    input: JString<'_>,
) -> jstring {
    let response = catch_unwind(AssertUnwindSafe(|| -> Option<String> {
        let root: String = env.get_string(&path).ok()?.into();
        let raw: String = env.get_string(&input).ok()?.into();
        if raw.len() > 8192 || !Path::new(&root).is_absolute() {
            return None;
        }
        let intent: Action = serde_json::from_str(&raw).ok()?;
        let now = chrono::Utc::now().timestamp();
        let engine = ENGINE.get_or_init(|| Engine::new(Path::new(&root), Http::default(), now));
        Some(engine.dispatch(intent, now).to_string())
    }))
    .ok()
    .flatten();
    env.new_string(response.as_deref().unwrap_or(ERROR))
        .map(|v| v.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_dev_roy_vtuber_NativeBridge_work(
    _env: JNIEnv<'_>,
    _receiver: JObject<'_>,
    epoch: jlong,
) -> jboolean {
    catch_unwind(|| {
        ENGINE
            .get()
            .is_some_and(|e| e.work(epoch as u64, chrono::Utc::now().timestamp()))
    })
    .unwrap_or(false)
    .into()
}

static IMAGES: OnceLock<Http> = OnceLock::new();
#[no_mangle]
pub extern "system" fn Java_dev_roy_vtuber_NativeBridge_artwork(
    mut env: JNIEnv<'_>,
    _receiver: JObject<'_>,
    path: JString<'_>,
    url: JString<'_>,
) -> jstring {
    let result = catch_unwind(AssertUnwindSafe(|| -> Option<String> {
        let root: String = env.get_string(&path).ok()?.into();
        let uri: String = env.get_string(&url).ok()?.into();
        if !Path::new(&root).is_absolute() {
            return None;
        }
        let file =
            crate::artwork::image_file(IMAGES.get_or_init(Http::default), Path::new(&root), &uri)
                .ok()?;
        file.to_str().map(str::to_owned)
    }))
    .ok()
    .flatten();
    env.new_string(result.unwrap_or_default())
        .map(|v| v.into_raw())
        .unwrap_or(std::ptr::null_mut())
}
