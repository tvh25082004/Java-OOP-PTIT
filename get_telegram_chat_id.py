import urllib.request
import json
import ssl
import sys

print("====================================")
token = input("Nhập TELEGRAM BOT TOKEN của bạn dán vào đây (Enter): ").strip()

if not token:
    print("Bạn chưa nhập Token, phần mềm sẽ thoát.")
    sys.exit()

URL = f"https://api.telegram.org/bot{token}/getUpdates"

def get_updates():
    print(f"\nĐang lấy thông tin các tin nhắn gần nhất gửi tới Bot...")
    req = urllib.request.Request(URL)
    
    # Bỏ qua chứng chỉ SSL nếu chạy trên local chưa setup
    ctx = ssl.create_default_context()
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE

    try:
        with urllib.request.urlopen(req, context=ctx) as response:
            res_data = response.read()
            data = json.loads(res_data.decode('utf-8'))
            
            if not data.get("ok"):
                print("Lỗi từ API Telegram:", data)
                return

            results = data.get("result", [])
            if not results:
                print("Chưa có tin nhắn mới nào gửi cho Bot.")
                print(">> HƯỚNG DẪN: Mở Telegram, Add con bot vào nhóm hoặc nhắn riêng cho nó 1 câu rồi chạy lại script này!!")
                return
            
            print("\n🎉 ĐÃ TÌM THẤY CHAT ID (NẾU LÀ NHÓM SẼ CÓ DẤU TRỪ '-' Ở ĐẦU):")
            found_chats = {}
            for event in results:
                # Có thể là tin nhắn thường hoặc post trong channel
                message = event.get("message") or event.get("channel_post") or event.get("my_chat_member")
                
                if message:
                    chat = message.get("chat", {})
                    chat_id = chat.get("id")
                    chat_title = chat.get("title") or chat.get("first_name", "Không rõ tên")
                    text = message.get("text", "(hành động join nhóm / ảnh / v.v)")
                    
                    if chat_id:
                        found_chats[chat_id] = {
                            "title": chat_title,
                            "text": text
                        }

            for cid, info in found_chats.items():
                print(f"👉 Chat ID: {cid} | Thuộc về: {info['title']} | Chat gần đây: {info['text']}")
            
            print("\n=> Hãy dùng chính CHAT ID và TOKEN này điền vào GitLab Settings nhé!")
            
    except Exception as e:
        print(f"Lỗi khi kết nối (Có thể Token của bạn bị sai): {e}")

if __name__ == "__main__":
    get_updates()
