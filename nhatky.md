# Nhật ký làm bài tập

## Thông tin chung
- **Tên ứng dụng:** Study Planner - Lập lịch học tập cá nhân bằng thuật toán tối ưu
- **Môn học:** Phát triển ứng dụng trên thiết bị di động
- **Đề tài:** Ứng dụng thuật toán tối ưu trong bài toán lập lịch học tập cá nhân
- **Sinh viên thực hiện:** Nguyễn Văn Thanh
- **MSSV:** K235480106064

---

## 1. Ý tưởng ban đầu và các yêu cầu đặt ra

### Ý tưởng ban đầu
Trong quá trình học tập, sinh viên thường có nhiều môn cần học trong tuần nhưng khó sắp xếp thời gian hợp lý do trùng lịch bận, deadline sát nhau và mức độ ưu tiên khác nhau. Từ nhu cầu đó, em đề xuất xây dựng ứng dụng **Study Planner** giúp người dùng lập lịch học tập cá nhân tự động cho 1 tuần (Thứ 2 đến Chủ nhật).

Ứng dụng cho phép nhập danh sách môn học, chọn các khung giờ rảnh, sau đó hệ thống tự sinh lịch học phù hợp. Điểm nhấn của ứng dụng là áp dụng và so sánh hai thuật toán tối ưu: **Greedy (Tham lam)** và **Genetic Algorithm (Di truyền)**.

### Các yêu cầu đặt ra
- **Nền tảng:** Ứng dụng Android, viết bằng Kotlin.
- **Hoạt động offline 100%:** Không cần kết nối Internet.
- **Quản lý môn học:** Thêm/sửa/xóa môn học với các thông tin: tên môn, thời lượng (1-20 giờ), deadline (Thứ 2 - Chủ nhật), độ ưu tiên (Thấp/Trung bình/Cao).
- **Thiết lập giờ rảnh:** Lưới 7 ngày x 15 khung giờ (07:00-22:00, mỗi slot 1 giờ), cho phép đánh dấu Rảnh/Bận và lưu cục bộ.
- **Sinh lịch học tự động:**
  - Thuật toán **Greedy**: ưu tiên môn có độ ưu tiên cao/deadline sớm, xếp vào slot rảnh sớm nhất.
  - Thuật toán **Genetic Algorithm**: tối ưu lịch bằng quần thể, chọn lọc, lai ghép, đột biến, elitism và cơ chế sửa chữa.
- **Ràng buộc bài toán:**
  - *Ràng buộc cứng:* không xếp vào slot bận, không trùng 2 môn trong cùng 1 slot, cố gắng đủ số giờ cho từng môn.
  - *Ràng buộc mềm:* ưu tiên xếp môn quan trọng sớm, phạt khi vượt deadline, phạt khi học liên tục quá 3 giờ trong cùng một ngày.
- **So sánh thuật toán:** Hiển thị bảng đối chiếu thời gian chạy (ms), số vi phạm ràng buộc cứng, điểm fitness và kết luận thuật toán tốt hơn.
- **Giao diện:** Dùng XML + Material Design 3, có BottomNavigationView với 4 tab (Môn học, Giờ rảnh, Lịch học, So sánh), hiển thị lịch theo từng ngày.
- **Công nghệ lưu trữ/xử lý:** Room Database cho môn học, SharedPreferences cho ma trận giờ rảnh, Kotlin Coroutines để chạy thuật toán trên luồng nền.

### Ảnh ý tưởng ban đầu
![Ý tưởng ban đầu 1](images/y_tuong1.png)

![Ý tưởng ban đầu 2](images/y_tuong2.png)

---

## 2. Quá trình trao đổi với công cụ AI và prompt cuối cùng dùng trong AI Studio

### Quá trình trao đổi với công cụ AI
Em sử dụng **Google AI Studio (Gemini)** để hỗ trợ lên ý tưởng cấu trúc dự án và sinh mã nguồn ban đầu. Quá trình trao đổi diễn ra theo các bước:

1. **Mô tả bài toán và mục tiêu:** Em trình bày đề tài “ứng dụng thuật toán tối ưu trong bài toán lập lịch học tập cá nhân”, yêu cầu app Android offline, có 2 thuật toán Greedy và GA để so sánh.
2. **Chốt yêu cầu chức năng và dữ liệu:** Em yêu cầu AI thiết kế mô hình dữ liệu `StudyTask`, ma trận giờ rảnh 7x15, các ràng buộc cứng/mềm và hàm fitness rõ ràng.
3. **Yêu cầu kiến trúc và công nghệ:** Em yêu cầu dùng Kotlin + XML + Material Design 3, Room, SharedPreferences, Coroutines, chia theo package `data/algorithm/repository/ui`.
4. **Tinh chỉnh kết quả sinh code:** Sau khi AI sinh code, em rà soát lại các phần quan trọng như logic GA (selection/crossover/mutation/repair/elitism), cách tính vi phạm, giao diện tab lịch và tab so sánh, sau đó yêu cầu AI chỉnh/sửa cho khớp yêu cầu đồ án.
5. **Hoàn thiện để build được:** Em kiểm tra lại cấu hình Gradle, quyền/manifest, và các màn hình để đảm bảo dự án có thể mở và biên dịch trong Android Studio.

### Ảnh quá trình trao đổi/sinh code với AI
![Sinh code với AI - 1](images/ai_code.png)

![Sinh code với AI - 2](images/ai_code2.png)

### Prompt cuối cùng dùng trong AI Studio
```text
Hãy tạo cho tôi một ứng dụng Android tên là "Study Planner" (lập lịch học tập cá nhân) bằng Kotlin, chạy offline 100%.

Mục tiêu:
- Ứng dụng giúp sinh viên lập lịch học 1 tuần (Thứ 2 đến Chủ nhật), mỗi ngày có 15 slot (07:00-22:00, mỗi slot 1 giờ).
- Cho phép nhập môn học, chọn giờ rảnh, tự sinh lịch học bằng thuật toán tối ưu và so sánh 2 thuật toán.

Chức năng bắt buộc:
1. Tab "Môn học":
   - CRUD môn học: tên môn, thời lượng (1-20 giờ), deadline (0=Thứ 2 ... 6=Chủ nhật), độ ưu tiên (1=Thấp, 2=Trung bình, 3=Cao).
   - Hiển thị danh sách bằng RecyclerView + CardView, có màu theo độ ưu tiên, vuốt để xóa.
   - Có nút tạo dữ liệu mẫu nhanh (5/10/15 môn).
2. Tab "Giờ rảnh":
   - Lưới 7 ngày x 15 slot, chạm để đổi trạng thái Rảnh/Bận.
   - Nút "Chọn tất cả" và "Đặt lại giờ hành chính".
   - Lưu ma trận rảnh/bận bằng SharedPreferences.
3. Tab "Lịch học":
   - Nút sinh lịch bằng Genetic Algorithm và nút sinh lịch bằng Greedy.
   - Hiển thị lịch theo từng ngày (TabLayout T2-CN), có nhãn "Đúng hạn/Trễ hạn".
4. Tab "So sánh":
   - Chạy cả Greedy và GA trên cùng dữ liệu đầu vào.
   - Hiển thị bảng: thời gian chạy (ms), số vi phạm ràng buộc cứng, điểm fitness.
   - Đưa kết luận thuật toán nào tốt hơn.

Ràng buộc và thuật toán:
- Ràng buộc cứng: không xếp vào slot bận; không xếp trùng 2 môn trong 1 slot; cố gắng xếp đủ durationHours cho mỗi môn.
- Ràng buộc mềm: thưởng khi xếp môn ưu tiên cao vào ngày sớm; phạt khi vượt deadline; phạt khi học liên tục quá 3 giờ/ngày.
- Greedy: sắp xếp môn theo ưu tiên cao -> deadline sớm -> thời lượng lớn, rồi xếp vào slot rảnh sớm nhất.
- Genetic Algorithm: khởi tạo quần thể, fitness, tournament selection, crossover theo ngày, mutation (move/add/remove/swap), repair để loại vi phạm cứng, elitism, trả về cá thể tốt nhất.

Công nghệ và kiến trúc:
- Kotlin, Android XML Layout, Material Design 3, BottomNavigationView, Fragment, RecyclerView, CardView, TabLayout.
- Room Database lưu môn học; SharedPreferences lưu availability.
- Kotlin Coroutines (Dispatchers.Default cho thuật toán, lifecycleScope cho UI).
- Cấu trúc package: data (db/model/prefs), algorithm, repository, ui (tasks/availability/schedule/benchmark).
- Code rõ ràng, có chú thích ngắn, chạy được trên Android Studio (minSdk 24, targetSdk 34).

Hãy sinh đầy đủ mã nguồn (Gradle, Manifest, layout XML, Kotlin code) để tôi có thể build và chạy.
```

---

## 3. Các bước sinh code, push lên GitHub, pull về và biên dịch trong Android Studio

### Bước 1: Sinh code bằng AI Studio
- Nhập prompt cuối cùng vào Google AI Studio.
- Nhận mã nguồn do AI sinh ra (cấu trúc project Android, code Kotlin, layout XML, Gradle).
- Sao chép/ghép mã nguồn vào project local, rà soát và chỉnh sửa các lỗi nhỏ để phù hợp với yêu cầu bài tập.

*(Ảnh minh họa bước này đã đính kèm ở mục 2: `ai_code.png`, `ai_code2.png`.)*

### Bước 2: Khởi tạo Git và push code lên GitHub
- Mở terminal tại thư mục dự án.
- Khởi tạo repository, thêm file, commit và push lên GitHub.

Các lệnh sử dụng (minh họa):
```bash
git init
git add .
git commit -m "Initial commit: StudyPlanner - Greedy & GA scheduling app"
git branch -M main
git remote add origin <URL_REPO_GITHUB>
git push -u origin main
```

![Push code lên GitHub](images/push_code.png)

### Bước 3: Pull/clone code về máy và mở bằng Android Studio
- Clone hoặc pull repository từ GitHub về máy.
- Mở Android Studio -> **Open** -> chọn thư mục dự án `StudyPlanner`.
- Chờ Android Studio đồng bộ Gradle (Sync Gradle) và tải các dependency cần thiết.

Lệnh minh họa:
```bash
git clone <URL_REPO_GITHUB>
# hoặc nếu đã có repo local:
git pull origin main
```

### Bước 4: Biên dịch và chạy trong Android Studio
- Chọn thiết bị chạy (máy ảo Emulator hoặc điện thoại thật bật USB Debugging).
- Nhấn **Run** để Android Studio build và cài ứng dụng.
- Kiểm tra các chức năng chính: thêm môn học, thiết lập giờ rảnh, sinh lịch bằng GA/Greedy, xem bảng so sánh.

![Build/Run trong Android Studio - 1](images/android_build1.png)

![Build/Run trong Android Studio - 2](images/android_build2.png)

---

## 4. Ảnh ứng dụng chạy trên điện thoại thật

Sau khi build thành công, em cài và chạy ứng dụng trên điện thoại Android thật để kiểm tra giao diện và chức năng hoạt động ổn định.

### Hình ảnh kết quả chạy thực tế
![Ứng dụng chạy trên điện thoại thật - 1](images/app_ten_dt1.jpg)

![Ứng dụng chạy trên điện thoại thật - 2](images/app_tren_dt2.jpg)

---

## 5. Kết quả đạt được và tự đánh giá

### Kết quả đạt được
- Xây dựng được ứng dụng Study Planner chạy offline trên Android.
- Hoàn thành các chức năng chính: quản lý môn học, thiết lập giờ rảnh, sinh lịch bằng Greedy/GA, so sánh hai thuật toán.
- Ứng dụng mô phỏng được cách áp dụng thuật toán tối ưu vào bài toán lập lịch học tập cá nhân có ràng buộc.

### Hạn chế và hướng phát triển
- GA có tính ngẫu nhiên nên kết quả mỗi lần chạy có thể khác nhau đôi chút.
- Chưa có chức năng nhắc nhở thông báo (notification) theo lịch học.
- Hướng phát triển: thêm xuất lịch ra PDF/Calendar, thêm ràng buộc nghỉ giải lao, cải thiện hàm fitness và lưu nhiều phương án lịch.
