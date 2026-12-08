package scoremanager.main;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import bean.User;
import dao.SubscriptionDAO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;

public class PaymentSelectAction extends Action {

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse res)
            throws Exception {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/scoremanager/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        int user_id = user.getUser_id();

        String plan = req.getParameter("plan");

        // プラン選択時点の日時
        LocalDateTime startDate = LocalDateTime.now();

        SubscriptionDAO dao = new SubscriptionDAO();

        // 現在契約中なら、現在の終了日時を開始予定日にする
        LocalDateTime currentEndDate = dao.selectEndDate(user_id);

        if (currentEndDate != null) {
            startDate = currentEndDate;
        }

        // 終了予定日
        LocalDateTime endDate;

        switch (plan) {
            case "1":
                endDate = startDate.plusDays(1);
                break;

            case "2":
                endDate = startDate.plusMonths(1);
                break;

            case "3":
                endDate = startDate.plusMonths(3);
                break;

            default:
                throw new IllegalArgumentException("不正なプランです");
        }

        // 日付の表示形式
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm");

        req.setAttribute("plan", plan);
        req.setAttribute("startDate", startDate.format(formatter));
        req.setAttribute("endDate", endDate.format(formatter));

        req.getRequestDispatcher(
            "/scoremanager/main/payment_select.jsp"
        ).forward(req, res);
    }
}