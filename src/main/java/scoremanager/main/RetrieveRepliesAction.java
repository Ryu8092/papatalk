
package scoremanager.main;

import java.sql.Timestamp;
import java.util.List;

import bean.Post;
import bean.Replies;
import bean.ReportReason;
import bean.User;
import dao.PostDAO;
import dao.RepliesDAO;
import dao.ReportReasonDAO;
import dao.SubscriptionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;

public class RetrieveRepliesAction extends Action {

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse res)
            throws Exception {

        req.setCharacterEncoding("UTF-8");

        // セッション取得
        HttpSession session = req.getSession(false);

        // ログイン確認
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(
                req.getContextPath() + "/scoremanager/Login.action"
            );
            return;
        }

        // ログインユーザー取得
        User user = (User) session.getAttribute("user");

        // 管理者判定
        boolean isAdmin = user.getUser_status() == 9;

        // サブスク加入状態をDBから最新取得
        SubscriptionDAO subscriptionDao = new SubscriptionDAO();
        boolean isSubscriber = subscriptionDao.select(user.getUser_id());

        // セッションから通報完了メッセージを取得
        String reportMessage = (String) session.getAttribute("reportMessage");

        if (reportMessage != null) {
            req.setAttribute("reportMessage", reportMessage);
            session.removeAttribute("reportMessage");
        }

        try {
            // 投稿ID取得
            String postIdStr = req.getParameter("post_id");

            if (postIdStr == null || postIdStr.isEmpty()) {
                res.sendRedirect(
                    req.getContextPath()
                    + "/scoremanager/main/RetrievePosts.action"
                );
                return;
            }

            int postId = Integer.parseInt(postIdStr);

            // 投稿詳細取得
            PostDAO postDao = new PostDAO();
            Post post = postDao.selectId(postId);

            // 存在しない投稿の場合
            if (post == null) {
                res.sendRedirect(
                    req.getContextPath()
                    + "/scoremanager/main/RetrievePosts.action"
                );
                return;
            }

            // 投稿日から7日以内か判定
            boolean isWithinSevenDays = false;

            Timestamp postDate = post.getPost_date();

            if (postDate != null) {

                Timestamp limitDate = Timestamp.valueOf(
                    postDate.toLocalDateTime().plusDays(7)
                );

                Timestamp now = new Timestamp(System.currentTimeMillis());

                isWithinSevenDays = now.before(limitDate);
            }

            // 詳細閲覧可能か判定
            boolean canViewDetail =
                isAdmin || isSubscriber || isWithinSevenDays;

            // 閲覧不可なら掲示板一覧へ戻す
            if (!canViewDetail) {
                res.sendRedirect(
                    req.getContextPath()
                    + "/scoremanager/main/RetrievePosts.action"
                );
                return;
            }

            // 投稿情報をリクエストにセット
            req.setAttribute("post", post);

            // 返信一覧取得
            RepliesDAO repliesDao = new RepliesDAO();
            List<Replies> replyList =
                repliesDao.selectByPostId(postId);

            req.setAttribute("replyList", replyList);

            // 通報理由一覧取得
            ReportReasonDAO reportReasonDao = new ReportReasonDAO();
            List<ReportReason> reportReasons =
                reportReasonDao.getAll();

            req.setAttribute("reportReasons", reportReasons);

            // 返信一覧画面へ
            req.getRequestDispatcher(
                "/scoremanager/main/replay.jsp"
            ).forward(req, res);

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException(
                "返信一覧の取得に失敗しました。", e
            );
        }
    }
}
