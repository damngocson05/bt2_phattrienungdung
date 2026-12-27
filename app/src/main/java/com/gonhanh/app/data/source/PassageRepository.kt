package com.gonhanh.app.data.source

import com.gonhanh.app.data.model.Difficulty
import com.gonhanh.app.data.model.Language
import com.gonhanh.app.data.model.Passage

class PassageRepository {

    private val passages: List<Passage> = listOf(
        // ==================== TIẾNG VIỆT - DỄ (20-30 từ, không dấu câu) ====================
        Passage(
            id = "vi_easy_1",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.EASY,
            text = "Buổi sáng hôm nay trời trong xanh và mát mẻ em thức dậy sớm tập thể dục ngoài sân rồi ăn sáng cùng gia đình trước khi đi học"
        ),
        Passage(
            id = "vi_easy_2",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.EASY,
            text = "Cuối tuần này bạn bè rủ nhau đi dạo quanh công viên xanh mát để hít thở không khí trong lành và ngắm hoa nở rực rỡ"
        ),
        Passage(
            id = "vi_easy_3",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.EASY,
            text = "Luyện gõ phím mỗi ngày giúp chúng ta làm việc nhanh hơn và tiết kiệm nhiều thời gian khi soạn thảo văn bản trên điện thoại"
        ),
        Passage(
            id = "vi_easy_4",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.EASY,
            text = "Mùa thu về mang theo những cơn gió nhẹ nhàng thổi qua hàng cây xanh bên đường làm lòng người thêm bình yên và thư thái"
        ),
        Passage(
            id = "vi_easy_5",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.EASY,
            text = "Đọc sách mỗi tối trước khi ngủ là một thói quen tốt giúp mở rộng kiến thức nuôi dưỡng tâm hồn và giảm căng thẳng"
        ),

        // ==================== TIẾNG VIỆT - VỪA (35-50 từ, có dấu câu) ====================
        Passage(
            id = "vi_med_1",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.MEDIUM,
            text = "Mỗi buổi sáng, tôi thường pha một tách cà phê nóng, ngồi bên cửa sổ ngắm nhìn phố phường thức giấc. Tiếng xe cộ rộn ràng, tiếng chim hót líu lo tạo nên bản nhạc quen thuộc. Bạn có thích cảm giác bình yên ấy không?"
        ),
        Passage(
            id = "vi_med_2",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.MEDIUM,
            text = "Để gõ tiếng Việt nhanh và chính xác, bạn hãy giữ nhịp độ ổn định thay vì cố gắng vội vàng. Lúc đầu, hãy chú ý đặt đúng dấu thanh; sau đó, tốc độ sẽ tăng lên một cách tự nhiên. Kiên trì luyện tập mỗi ngày nhé!"
        ),
        Passage(
            id = "vi_med_3",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.MEDIUM,
            text = "Chiều nay, cơn mưa rào bất chợt đổ xuống khiến mọi người vội vã tìm chỗ trú. May mắn thay, tôi mang theo chiếc ô nhỏ trong ba lô. Sau cơn mưa, bầu trời bỗng sáng bừng, không khí mát mẻ và dễ chịu vô cùng."
        ),
        Passage(
            id = "vi_med_4",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.MEDIUM,
            text = "Khi làm việc nhóm, lắng nghe quan trọng không kém việc trình bày. Một ý kiến hay chỉ phát huy giá trị khi mọi người tôn trọng nhau: biết góp ý thẳng thắn, biết chia sẻ và cùng hướng tới mục tiêu chung."
        ),
        Passage(
            id = "vi_med_5",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.MEDIUM,
            text = "Du lịch không chỉ là những chuyến đi xa để chụp ảnh, mà còn là cơ hội khám phá văn hóa mới. Ở mỗi vùng đất, ta học được cách sống chậm lại, thưởng thức món ăn địa phương và trò chuyện với những người bạn thú vị."
        ),

        // ==================== TIẾNG VIỆT - KHÓ (50-70 từ, số & ký hiệu) ====================
        Passage(
            id = "vi_hard_1",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.HARD,
            text = "Báo cáo quý 3/2025 ghi nhận doanh thu đạt 12,5 tỷ đồng, tăng 18,4% so với cùng kỳ năm 2024! Các nhóm sản phẩm #1 và #2 chiếm 75% tổng đơn hàng. Mọi thắc mắc xin gửi về hotro@gonhanh.vn hoặc gọi số (028) 3812-4567 trước 17:30 ngày 30/09 để được giải đáp."
        ),
        Passage(
            id = "vi_hard_2",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.HARD,
            text = "Để tối ưu mật khẩu, hãy dùng ít nhất 12 ký tự gồm chữ hoa, chữ thường, số (0-9) và ký hiệu như @, #, $, % hoặc &. Ví dụ: \"MuaThu@2025!\" an toàn hơn nhiều so với \"123456\". Tuy nhiên, đừng dùng cùng 1 mật khẩu cho hơn 2 tài khoản quan trọng nhé!"
        ),
        Passage(
            id = "vi_hard_3",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.HARD,
            text = "Lịch trình chuyến đi Đà Lạt (từ 14/11 đến 17/11): ngày 1 khởi hành lúc 06:30, ghé trạm dừng chân số 45 và nhận phòng giá 850.000đ/đêm. Giảm ngay 15% khi đặt qua mã \"DALAT15\" + miễn phí 2 vé tham quan vườn hoa! Liên hệ: 0901-234-567 nếu cần đổi giờ."
        ),
        Passage(
            id = "vi_hard_4",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.HARD,
            text = "Trong bài kiểm tra tốc độ lần #8, bạn An đạt 68 WPM với độ chính xác 96,5% trong thời gian 60 giây. Công thức tính điểm: (340 / 5) * 100% = 68 từ/phút! Nếu giảm được 4 lỗi xuống còn 1-2 lỗi, mục tiêu 75+ WPM hoàn toàn khả thi ở tuần tới."
        ),
        Passage(
            id = "vi_hard_5",
            language = Language.VIETNAMESE,
            difficulty = Difficulty.HARD,
            text = "Hóa đơn #HD-2025/09 gồm: 2 cuốn sách giá 120.000đ + 3 cây bút giá 15.000đ/cây; tổng tạm tính là 285.000đ. Khách hàng VIP được chiết khấu 10% (-28.500đ), còn lại 256.500đ (đã bao gồm 8% thuế VAT). Vui lòng kiểm tra kỹ mã đơn hàng & thanh toán trước 20:00 hôm nay!"
        ),

        // ==================== ENGLISH - EASY (20-30 words, no punctuation) ====================
        Passage(
            id = "en_easy_1",
            language = Language.ENGLISH,
            difficulty = Difficulty.EASY,
            text = "The sun shines bright over the quiet green park while birds sing sweet songs in the tall trees near the calm lake"
        ),
        Passage(
            id = "en_easy_2",
            language = Language.ENGLISH,
            difficulty = Difficulty.EASY,
            text = "Typing every single day helps your fingers move faster and makes writing short notes on your phone much easier than before"
        ),
        Passage(
            id = "en_easy_3",
            language = Language.ENGLISH,
            difficulty = Difficulty.EASY,
            text = "Fresh warm bread smells wonderful in the early morning when people walk down the street to start a brand new busy day"
        ),
        Passage(
            id = "en_easy_4",
            language = Language.ENGLISH,
            difficulty = Difficulty.EASY,
            text = "Reading good books before going to sleep brings calm thoughts and helps our minds rest well through the long quiet night"
        ),
        Passage(
            id = "en_easy_5",
            language = Language.ENGLISH,
            difficulty = Difficulty.EASY,
            text = "Cool autumn winds blow golden leaves across the wide path as friends walk together and talk about their favorite weekend plans"
        ),

        // ==================== ENGLISH - MEDIUM (35-50 words, with punctuation) ====================
        Passage(
            id = "en_med_1",
            language = Language.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            text = "Every morning, I brew a hot cup of coffee and sit near the window to watch the city wake up. Cars move along the wet streets, while neighbors greet each other warmly. Have you ever noticed how peaceful early mornings feel?"
        ),
        Passage(
            id = "en_med_2",
            language = Language.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            text = "To improve your typing speed, focus on accuracy before chasing higher numbers. Keep a steady rhythm, relax your hands, and avoid rushing through tricky words; soon, muscle memory will do the hard work for you. Practice ten minutes daily!"
        ),
        Passage(
            id = "en_med_3",
            language = Language.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            text = "Last Saturday, a sudden rainstorm caught everyone by surprise at the outdoor market. Vendors quickly covered their fresh fruit, and shoppers hurried under nearby awnings. Ten minutes later, bright sunlight broke through the clouds, leaving a lovely rainbow above the rooftops."
        ),
        Passage(
            id = "en_med_4",
            language = Language.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            text = "Good teamwork depends on clear communication as much as individual talent. When teammates listen carefully, great ideas grow stronger: people ask thoughtful questions, share honest feedback, and celebrate small wins together. That spirit turns difficult projects into rewarding experiences."
        ),
        Passage(
            id = "en_med_5",
            language = Language.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            text = "Traveling to unfamiliar places teaches us more than any guidebook ever could. You learn to adapt when plans change, taste local dishes you cannot pronounce, and find humor in small mistakes. Often, the best memories come from unexpected detours along the road."
        ),

        // ==================== ENGLISH - HARD (50-70 words, numbers & symbols) ====================
        Passage(
            id = "en_hard_1",
            language = Language.ENGLISH,
            difficulty = Difficulty.HARD,
            text = "In Q3/2025, total online sales reached $48,950, up 14.5% compared to 2024! Products #102 & #205 generated 62% of all customer orders. For fast invoice updates, email support@gonhanh.app or call (415) 555-0198 between 08:30 and 17:00, Monday through Friday. Apply promo code \"SAVE10\" for 10% off your next order right now!"
        ),
        Passage(
            id = "en_hard_2",
            language = Language.ENGLISH,
            difficulty = Difficulty.HARD,
            text = "Strong passwords should include at least 12 characters: uppercase letters, lowercase letters, digits (0-9), and symbols like @, #, $, % or &. For example, \"Cloud#94!Sky\" is much safer than \"password123\". Also, never reuse the exact same password across 2 or more critical accounts if you value your personal online data security!"
        ),
        Passage(
            id = "en_hard_3",
            language = Language.ENGLISH,
            difficulty = Difficulty.HARD,
            text = "Flight #VN-408 departs Gate 14 at 07:45 on 19/10 and arrives at 10:15 local time. Checked bags over 23 kg cost $35 extra, plus 8% airport tax. Need seat 12A or 12C? Confirm via travel@skyline.org before 21:30 tonight, or call +84-28-3999-1122 for quick priority check-in and boarding assistance at Terminal 2!"
        ),
        Passage(
            id = "en_hard_4",
            language = Language.ENGLISH,
            difficulty = Difficulty.HARD,
            text = "In typing test #12, Alex scored 74 WPM with 97.5% accuracy over 60 seconds. The formula (370 / 5) * 1.0 = 74 words per minute shows steady progress! Cutting errors from 5 down to 1-2 per round will easily push his daily average score past 80+ WPM by next week."
        ),
        Passage(
            id = "en_hard_5",
            language = Language.ENGLISH,
            difficulty = Difficulty.HARD,
            text = "Order #INV-904 from 05/08 includes: 3 spiral notebooks at $4.50 each + 2 blue gel pens at $1.75 each; subtotal equals $17.00. VIP members get a 20% discount (-$3.40), bringing the total to $13.60 (excluding 5% sales tax). Please carefully review items #1-#2 & pay safely online via pay@store.net before 23:59 tonight!"
        )
    )

    fun getRandomPassage(
        language: Language,
        difficulty: Difficulty,
        excludeId: String? = null
    ): Passage {
        val candidates = passages.filter { it.language == language && it.difficulty == difficulty }
        val filtered = if (excludeId != null && candidates.size > 1) {
            candidates.filter { it.id != excludeId }
        } else {
            candidates
        }
        return filtered.random()
    }
}
