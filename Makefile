.PHONY: help run run-docker push clean logs docker-down

# Biến môi trường mặc định nếu không truyền vào
Port ?= 8080
MSG ?= "Auto commit via Makefile"
BRANCH ?= $(shell git rev-parse --abbrev-ref HEAD)

# Rule mặc định khi chỉ gõ 'make'
.DEFAULT_GOAL := help

help: ## Hiển thị thông tin hướng dẫn các lệnh Make
	@echo "Danh sách các lệnh Make hỗ trợ:"
	@echo "  make help                 - Hiển thị trợ giúp này"
	@echo "  make run Port=9000        - Chạy ứng dụng Spring Boot ở local (mặc định Port=$(Port))"
	@echo "  make run-docker           - Build và chạy ứng dụng bằng Docker Compose (chạy full)"
	@echo "  make docker-down          - Dừng và xóa các container Docker của ứng dụng"
	@echo "  make push                 - Push code lên nhánh hiện tại (mặc định commit message tự động)"
	@echo "  make push MSG=\"...\"       - Push code lên Github kèm theo custom commit message"
	@echo "  make clean                - Clean thư mục build (target) và dừng Docker (xóa luôn cả volume nếu cần)"
	@echo "  make logs                 - Xem logs của ứng dụng chạy trong Docker"
	@echo "  make logs-db              - Xem logs của database trong Docker"

run: ## Chạy ứng dụng ở chế độ Local
	@echo "\n🚀 Đang khởi động ứng dụng Spring Boot local ở cổng $(Port)..."
	./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=$(Port)"

run-docker: ## Chạy full stack (app + database) sử dụng Docker
	@echo "\n🐳 Đang build và chạy Docker Compose (detached mode)..."
	docker-compose up --build -d
	@echo "✅ Docker containers đã chạy. Dùng 'make logs' để xem log."

docker-down: ## Dừng toàn bộ Docker service
	@echo "\n🛑 Đang dừng Docker containers..."
	docker-compose down

push: ## Push code lên Git
	@echo "\n⬆️ Đang đẩy code lên GitHub nhánh $(BRANCH)..."
	git add .
	git commit -m "$(MSG)" || true
	git push origin $(BRANCH)
	@echo "✅ Push thành công!"

clean: ## Dọn dẹp project (build, docker)
	@echo "\n🧹 Đang dọn dẹp thư mục target và xóa Docker containers / volumes cũ..."
	./mvnw clean
	docker-compose down -v --remove-orphans
	@echo "✅ Dọn dẹp hoàn tất!"

logs: ## Xem log của ứng dụng Docker
	@echo "\n📜 Đang hiển thị log của 'app' container (Ctrl+C để thoát)..."
	docker-compose logs -f app

logs-db: ## Xem log của database Docker
	@echo "\n📜 Đang hiển thị log của 'db' container (Ctrl+C để thoát)..."
	docker-compose logs -f db
