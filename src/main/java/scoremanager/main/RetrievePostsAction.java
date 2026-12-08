
package scoremanager.main;

import java.sql.Timestamp;
import java.util.List;

import bean.Post;
import bean.User;
import dao.PostDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;

public class RetrievePostsAction extends Action {

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        // セッション取得
        HttpSession session = request.getSession(false);

        // ログイン確認
        if (session == null || session.getAttribute("user") == null) {
            RequestDispatcher dispatcher =
                    request.getRequestDispatcher("/login.jsp");
            dispatcher.forward(request, response);
            return;
        }

        // ログインユーザー取得
        User user = (User) session.getAttribute("user");

        // 管理者判定
        boolean isAdmin = user.getUser_status() == 9;

        // サブスク加入状態を取得
        // Boolean.TRUE.equals() により false や null は未加入として扱う
        boolean isSubscriber =
                Boolean.TRUE.equals(session.getAttribute("subscription"));

        // 投稿一覧取得
        PostDAO dao = new PostDAO();
        List<Post> postList = dao.getAll();

        // 現在時刻
        Timestamp now = new Timestamp(System.currentTimeMillis());

        // 投稿ごとに詳細閲覧可能か判定
        for (Post post : postList) {

            boolean isWithinSevenDays = false;

            Timestamp postDate = post.getPost_date();

            if (postDate != null) {

                // 投稿日から7日後を計算
                Timestamp limitDate = Timestamp.valueOf(
                        postDate.toLocalDateTime().plusDays(7)
                );

                // 7日以内なら閲覧可能
                isWithinSevenDays = now.before(limitDate);
            }

            // 管理者・加入者・投稿から7日以内なら閲覧可能
            boolean canViewDetail =
                    isAdmin || isSubscriber || isWithinSevenDays;

            post.setDetail_allowed(canViewDetail);
        }

        // JSPに投稿一覧を渡す
        request.setAttribute("postList", postList);

        // 一般ユーザー
        if (!isAdmin) {

            RequestDispatcher dispatcher =
                    request.getRequestDispatcher(
                            "/scoremanager/main/bulletinboard_top.jsp"
                    );

            dispatcher.forward(request, response);
            return;
        }

        // 管理者
        RequestDispatcher dispatcher =
                request.getRequestDispatcher(
                        "/scoremanager/main/post_list.jsp"
                );

        dispatcher.forward(request, response);
    }
}
