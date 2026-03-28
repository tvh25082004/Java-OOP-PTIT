import urllib.request
import json
import ssl

# Token của bạn
BOT_TOKEN = "2156561160513934712:cuoWxFwZUnWAWzjnSwclcMfGeLkCuFodOSZRSDXSesBcWLykzfIXcroOYBqWKbFP"
URL = f"https://bot-api.zaloplatforms.com/bot{BOT_TOKEN}/getUpdates"

def get_updates():
    print("Đang lấy thông tin các tin nhắn gần nhất gửi tới Bot...")
    req = urllib.request.Request(URL, method="POST")
    req.add_header("Content-Type", "application/json")
    
    # Bỏ qua xác thực SSL nếu môi trường Python chưa cài chứng chỉ
    ctx = ssl.create_default_context()
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE

    try:
        with urllib.request.urlopen(req, data=b"{}", context=ctx) as response:
            res_data = response.read()
            data = json.loads(res_data.decode('utf-8'))
            
            if not data.get("ok"):
                print("Lỗi từ API Zalo:", data)
                return

            results = data.get("result", [])
            if not results:
                print("Chưa có tin nhắn nào. Bạn hãy vào nhóm có Bot và nhắn '@TênBot ping' rồi chạy lại tập lệnh này nhé!")
                return
            
            # Lọc ra các ID của group hoặc của user chat với bot
            found_chats = {}
            for update in results:
                message = update.get("message", {})
                chat = message.get("chat", {})
                chat_id = chat.get("id")
                chat_type = chat.get("type", "Không rõ")
                
                # Tuỳ loại API Zalo Bot, có thể dạng group hoặc người dùng
                if chat_id:
                    found_chats[chat_id] = chat_type

            if found_chats:
                print("\n=== KẾT QUẢ TÌM THẤY CHAT ID ===")
                for cid, ctype in found_chats.items():
                    print(f"- Chat ID: {cid}")
                print("\n=> Hãy copy 'Chat ID' bắt đầu bằng dấu '-' (nếu là nhóm) để dán vào cấu hình GitLab!")
            else:
                print("Có tin nhắn nhưng không tìm thấy Chat ID chuẩn.")

    except Exception as e:
        print(f"Lỗi khi kết nối: {e}")

if __name__ == "__main__":
    get_updates()
