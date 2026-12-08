package scoremanager.main;

import dao.ReportDao;
import dao.UserDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;

public class BanAccountUpdateAction extends Action {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws Exception {

        // セッション取得
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(
                request.getContextPath() + "/scoremanager/Login.action"
            );
            return;
        }

        // 通報されたユーザーIDを取得
        String reportedUserId =
            request.getParameter("reported_user_id");

        // 通報内容IDを取得
        String contentId =
            request.getParameter("report_content_id");

        // ユーザーIDのチェック
        if (reportedUserId == null
                || !reportedUserId.matches("[0-9]+")) {

            response.sendRedirect(
                request.getContextPath()
                + "/scoremanager/main/SingleScreenDisplay.action"
            );
            return;
        }

        int reported_user_id;

        try {
            reported_user_id = Integer.parseInt(reportedUserId);

            if (reported_user_id <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            response.sendRedirect(
                request.getContextPath()
                + "/scoremanager/main/SingleScreenDisplay.action"
            );
            return;
        }

        // 通報内容IDのチェック
        if (contentId == null || !contentId.matches("[1-3]")) {

            response.sendRedirect(
                request.getContextPath()
                + "/scoremanager/main/SingleScreenDisplay.action"
            );
            return;
        }

        int reportContentId = Integer.parseInt(contentId);

        // DAO
        UserDao dao = new UserDao();
        ReportDao reportDao = new ReportDao();
        //対応完了にする        
        reportDao.updateReportState(reported_user_id);

        // アカウント停止処理
        int result = dao.BanAccount(reported_user_id);

        if (result > 0) {

            // 停止成功
            request.getRequestDispatcher(
                "/scoremanager/main/report_complete.jsp"
            ).forward(request, response);

        } else {

            // 停止失敗時のメッセージをセッションに保存
            session.setAttribute(
                "stopMessage",
                "このユーザーはすでに停止されているか、存在しません。"
            );

            // 通報詳細画面を再表示する
            response.sendRedirect(
                request.getContextPath()
                + "/scoremanager/main/TherearenoViolators.action"
                + "?reported_user_id=" + reported_user_id
                + "&report_content_id=" + reportContentId
            );
        }
    }
}