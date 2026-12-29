# Study Planner - Ứng dụng lập lịch học tập cá nhân bằng thuật toán tối ưu

## Thông tin đề tài
- **Tên ứng dụng:** Study Planner - GA (Lập lịch học tập cá nhân)
- **Môn học:** Phát triển ứng dụng trên thiết bị di động
- **Đề tài:** Ứng dụng thuật toán tối ưu trong bài toán lập lịch học tập cá nhân

## Tác giả
- **Họ và tên:** Nguyễn Văn Thanh
- **Mã số sinh viên:** K235480106064

## Giới thiệu ứng dụng
Study Planner là ứng dụng Android giúp sinh viên lập lịch học tập cá nhân trong 1 tuần (Thứ 2 đến Chủ nhật). Ứng dụng cho phép người dùng nhập danh sách môn học cần học, chọn các khung giờ rảnh, sau đó tự động sinh lịch học phù hợp.

Ứng dụng cài đặt và so sánh hai thuật toán:
- **Greedy (Tham lam):** chọn slot rảnh sớm nhất cho môn có ưu tiên cao/deadline sớm.
- **Genetic Algorithm (Di truyền):** tối ưu lịch bằng tiến hóa quần thể (chọn lọc, lai ghép, đột biến, elitism) để cân bằng nhiều ràng buộc.

Ứng dụng hoạt động **offline 100%**, không cần Internet.

## Các chức năng chính
1. **Quản lý môn học (Tab Môn học)**
   - Thêm/sửa/xóa môn học (tên môn, thời lượng 1-20 giờ, deadline, độ ưu tiên).
   - Hiển thị danh sách bằng thẻ (CardView), có vạch màu theo độ ưu tiên.
   - Vuốt để xóa nhanh.
   - Tạo dữ liệu mẫu nhanh: 5 / 10 / 15 môn.

2. **Thiết lập giờ rảnh (Tab Giờ rảnh)**
   - Lưới 7 ngày (T2-CN) x 15 slot (07:00-22:00, mỗi slot 1 giờ).
   - Chạm để đổi trạng thái **Rảnh/Bận**.
   - Nút **Chọn tất cả** và **Đặt lại giờ hành chính**.
   - Tự động lưu bằng SharedPreferences.

3. **Sinh lịch học (Tab Lịch học)**
   - Sinh lịch bằng **Genetic Algorithm** hoặc **Greedy**.
   - Hiển thị lịch theo từng ngày (Tab T2-CN), sắp xếp theo giờ.
   - Hiển thị nhãn **Đạt hạn / Trễ hạn** cho từng slot.
   - Có trạng thái trống thân thiện khi chưa có lịch.

4. **So sánh thực nghiệm (Tab So sánh)**
   - Chạy cả Greedy và GA trên cùng dữ liệu đầu vào.
   - Chạy trên luồng nền (Kotlin Coroutines) để không đơ giao diện.
   - Bảng đối chiếu: thời gian chạy (ms), số vi phạm ràng buộc cứng, điểm fitness.
   - Kết luận tự động thuật toán nào tối ưu hơn.

## Mô hình dữ liệu & ràng buộc tối ưu
- **Rời rạc hóa thời gian:** 7 ngày x 15 slot/ngày (07:00-22:00), mỗi slot 1 giờ.
- **StudyTask:** `id`, `name`, `durationHours (1..20)`, `deadlineDay (0..6)`, `priority (1=Thấp, 2=TB, 3=Cao)`.
- **Availability:** ma trận Boolean 7x15 (`true` = rảnh, `false` = bận).

### Ràng buộc cứng (Hard Constraints)
- Không xếp vào slot bận.
- Không xếp trùng 2 môn vào cùng 1 slot.
- Cố gắng xếp đủ số giờ `durationHours` cho từng môn.

### Ràng buộc mềm / Hàm Fitness (Soft Constraints)
- Thưởng khi xếp môn ưu tiên cao vào ngày sớm.
- Phạt nặng khi xếp vượt `deadlineDay`.
- Phạt nhẹ khi một môn học liên tục quá 3 giờ trong cùng một ngày.

## Thuật toán
### 1. Greedy (Tham lam) - Đối chứng
- Sắp xếp môn theo: ưu tiên cao -> deadline sớm -> thời lượng lớn.
- Duyệt slot từ sớm đến muộn, gặp slot rảnh thì gán.
- Nhanh nhưng dễ rơi vào nghiệm chưa tối ưu toàn cục.

### 2. Genetic Algorithm (GA) - Thuật toán chính
- **Khởi tạo quần thể:** tạo nhiều lịch ngẫu nhiên hợp lệ cơ bản.
- **Fitness:** đánh giá dựa trên ràng buộc cứng/mềm.
- **Chọn lọc:** Tournament Selection.
- **Lai ghép:** crossover theo ngày (day-wise crossover).
- **Đột biến:** move/add/remove/swap slot ngẫu nhiên.
- **Sửa chữa (Repair):** loại bỏ vi phạm ô bận, cắt giờ dư, bổ sung giờ thiếu.
- **Elitism:** giữ lại cá thể tốt nhất qua các thế hệ.
- **Kết thúc:** trả về cá thể có fitness tốt nhất.

## Công nghệ sử dụng
- **Ngôn ngữ:** Kotlin
- **UI:** XML Layout, Material Design 3, ConstraintLayout, CardView, RecyclerView, BottomNavigationView, TabLayout
- **Lưu trữ cục bộ:** Room Database (môn học), SharedPreferences (ma trận giờ rảnh)
- **Bất đồng bộ:** Kotlin Coroutines (`Dispatchers.Default` cho thuật toán, `lifecycleScope` cho UI)
- **Kiến trúc đơn giản:** Repository + Fragment + Adapter
- **Thuật toán:** Tự cài đặt Greedy và Genetic Algorithm bằng Kotlin thuần (không dùng thư viện tối ưu ngoài)

## Hướng dẫn cài đặt và chạy ứng dụng
### Yêu cầu môi trường
- Android Studio (khuyến nghị phiên bản mới nhất, hỗ trợ AGP 8.5+)
- JDK 17
- Android SDK 34
- Thiết bị/emulator Android tối thiểu API 24 (Android 7.0)

### Cách chạy
1. Mở Android Studio -> **Open** -> chọn thư mục project `StudyPlanner`.
2. Đợi Android Studio đồng bộ Gradle (Sync Gradle).
3. Nếu thiếu Gradle Wrapper, chọn **File > Sync Project with Gradle Files** hoặc tạo wrapper bằng Android Studio.
4. Chọn thiết bị chạy (máy ảo hoặc điện thoại thật bật USB Debugging).
5. Nhấn **Run (Shift + F10)**.

### Cách sử dụng nhanh để demo
1. Vào tab **Môn học** -> menu góc phải -> chọn **Tạo 10 môn mẫu**.
2. Vào tab **Giờ rảnh** -> kiểm tra/điều chỉnh các ô rảnh-bận (dữ liệu tự lưu).
3. Vào tab **Lịch học** -> bấm **Sinh lịch (GA)** hoặc **Sinh lịch (Greedy)**.
4. Vào tab **So sánh** -> bấm **Chạy so sánh thực nghiệm** để xem bảng đối chiếu và kết luận.

## Cấu trúc thư mục chính
```text
app/src/main/java/com/thanhnguyen/studyplanner/
├── MainActivity.kt
├── data/
│   ├── db/ (Room Database)
│   ├── model/ (StudyTask, ScheduleSlot, ScheduleResult)
│   └── prefs/ (AvailabilityPrefs)
├── algorithm/ (GreedyScheduler, GeneticScheduler, ScheduleEvaluator)
├── repository/ (PlannerRepository)
└── ui/ (tasks, availability, schedule, benchmark)
```

## Ghi chú
- Ứng dụng chạy hoàn toàn offline.
- Thuật toán GA chạy trên luồng nền bằng Coroutines để tránh ANR.
- Kết quả GA có tính ngẫu nhiên nhẹ giữa các lần chạy (do bản chất thuật toán tiến hóa), nhưng chất lượng nhìn chung tốt hơn Greedy trên dữ liệu có nhiều ràng buộc.

## Chạy bằng VS Code (tùy chọn)
- Đã cài JDK 17, Android SDK (command-line tools) và các extension: Java, Kotlin, Gradle, XML.
- Mở thư mục dự án trong VS Code, dùng **Terminal > Run Task**:
  - `Android: Build Debug APK` -> build `app/build/outputs/apk/debug/app-debug.apk`
  - `Android: Install & Run` -> cài APK lên thiết bị/emulator đã kết nối `adb`
  - `Android: Launch MainActivity` -> mở ứng dụng
- Do đường dẫn dự án chứa dấu tiếng Việt, `cmd.exe` không truyền đúng tham số `-classpath` cho wrapper; đã tạo liên kết `C:\StudyPlannerBuild` trỏ tới thư mục dự án này và các task dùng `C:\StudyPlannerBuild\gradlew.bat`.
- Hoặc chạy trực tiếp: `C:\StudyPlannerBuild\gradlew.bat assembleDebug` / `C:\StudyPlannerBuild\gradlew.bat installDebug`.
- APK sau khi build: `app/build/outputs/apk/debug/app-debug.apk` (đã kiểm tra build thành công).
