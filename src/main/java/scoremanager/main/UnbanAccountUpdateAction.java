
package scoremanager.main;

import dao.UserDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;

public class UnbanAccountUpdateAction extends Action {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response) throws Exception {

        // ログイン状態を確認
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(
                    request.getContextPath() + "/scoremanager/Login.action");
            return;
        }

        // BAN解除対象のユーザーIDを取得
        String userId = request.getParameter("user_id");

        // ユーザーIDの入力チェック
        if (userId == null || !userId.matches("[0-9]+")) {
            session.setAttribute("unbanMessage",
                    "対象ユーザーIDが不正です。");

            response.sendRedirect(
                    request.getContextPath()
                    + "/scoremanager/main/BanList.action");
            return;
        }

        int user_id;

        try {
            user_id = Integer.parseInt(userId);

            if (user_id <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            session.setAttribute("unbanMessage",
                    "対象ユーザーIDが不正です。");

            response.sendRedirect(
                    request.getContextPath()
                    + "/scoremanager/main/BanList.action");
            return;
        }

     // BAN解除処理
        UserDao dao = new UserDao();
        int result = dao.releaseBan(user_id);

        if (result > 0) {

            // BAN解除完了画面へ遷移
            request.getRequestDispatcher(
                    "/scoremanager/main/unban_complate_screen.jsp")
                    .forward(request, response);

        } else {

            // 解除失敗時はメッセージを設定
            session.setAttribute("unbanMessage",
                    "このユーザーはBANされていないか、存在しません。");

            // BANユーザー一覧へ戻る
            response.sendRedirect(
                    request.getContextPath()
                    + "/scoremanager/main/BanList.action");
        }
    }
}
