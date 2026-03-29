import json
import urllib.error
import urllib.request
from app.core.config import settings


def analyze_image(module: str, image_url: str, question: str) -> tuple[str, int, str]:
    provider = "doubao"
    if not settings.doubao_api_key.strip():
        summary = f"未配置豆包密钥，已返回占位结果。模块:{module}，图片:{image_url}"
        return summary, 0, provider

    payload = {
        "model": settings.doubao_model,
        "messages": [
            {
                "role": "system",
                "content": "你是健康助手，请输出简洁中文结论。",
            },
            {
                "role": "user",
                "content": [
                    {"type": "text", "text": f"模块:{module}。问题:{question}"},
                    {"type": "image_url", "image_url": {"url": image_url}},
                ],
            },
        ],
        "temperature": 0.2,
    }
    data = json.dumps(payload).encode("utf-8")
    request = urllib.request.Request(
        settings.doubao_base_url,
        data=data,
        headers={
            "Authorization": f"Bearer {settings.doubao_api_key.strip()}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            body = response.read().decode("utf-8")
        parsed = json.loads(body)
        content = (
            parsed.get("choices", [{}])[0]
            .get("message", {})
            .get("content", "")
            .strip()
        )
        if not content:
            content = "豆包未返回有效内容"
        return content, 85, provider
    except urllib.error.HTTPError as error:
        detail = error.read().decode("utf-8", errors="ignore")
        return f"豆包请求失败:{error.code} {detail}", 0, provider
    except Exception as error:
        return f"豆包请求异常:{error}", 0, provider
