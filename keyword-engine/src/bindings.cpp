#include <napi.h>
#include <string>
#include <vector>
#include "keyword_engine.cpp"

Napi::Array ExtractKeywords(const Napi::CallbackInfo& info) {
    Napi::Env env = info.Env();
    if (info.Length() < 2 || !info[0].IsString() || !info[1].IsNumber()) {
        Napi::TypeError::New(env, "Expected (string text, number top_n)").ThrowAsJavaScriptException();
        return Napi::Array::New(env);
    }
    std::string text = info[0].As<Napi::String>().Utf8Value();
    int top_n = info[1].As<Napi::Number>().Int32Value();
    std::vector<std::string> keywords = extract_keywords(text, top_n);
    Napi::Array result = Napi::Array::New(env, keywords.size());
    for (size_t i = 0; i < keywords.size(); ++i)
        result[i] = Napi::String::New(env, keywords[i]);
    return result;
}

Napi::Object Init(Napi::Env env, Napi::Object exports) {
    exports.Set("extractKeywords", Napi::Function::New(env, ExtractKeywords));
    return exports;
}

NODE_API_MODULE(keyword_engine, Init)
