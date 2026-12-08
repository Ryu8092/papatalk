package scoremanager.main;
 
import bean.User;
import dao.SubscriptionDAO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;
 
public class PaymentDoneAction extends Action {
 
    @Override
    public void execute(HttpServletRequest req, HttpServletResponse res)
            throws Exception {
 
        // ログインユーザーを取得
        HttpSession session = req.getSession(false);
 
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/scoremanager/login.jsp");
            return;
        }
 
        User user = (User) session.getAttribute("user");
 
        // ユーザーIDを取得
        int user_id = user.getUser_id();
 
        // 選択したプランを取得
        String Splan = req.getParameter("plan");
        int plan = Integer.parseInt(Splan);
 
 
        // サブスク登録
        SubscriptionDAO dao = new SubscriptionDAO();
 
 
        // 契約情報を登録
        int result = dao.insert(user_id, plan);
        
        SubscriptionDAO subscriptionDao = new SubscriptionDAO();
        // サブスク加入状態を取得
        boolean subscription = subscriptionDao.select(user_id);

        // サブスク状態をセッションに格納
        session.setAttribute("subscription", subscription);
 
        // 登録成功
        if (result > 0) {
            res.sendRedirect(
                req.getContextPath()
                + "/scoremanager/main/PaymentComplate.action"
            );
        }
    }
}