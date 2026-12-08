
package scoremanager.main;

import java.util.List;

import bean.OsagariChat;
import bean.Product;
import bean.User;
import dao.OsagariChatDao;
import dao.ProductDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tool.Action;

public class AssignmentChatExecuteAction extends Action {

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        // ログイン確認
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(
                request.getContextPath()
                + "/scoremanager/main/Login.action"
            );
            return;
        }

        request.setCharacterEncoding("UTF-8");

        User loginUser = (User) session.getAttribute("user");
        int loginUserId = loginUser.getUser_id();

        // 商品ID取得
        String productIdStr = request.getParameter("product_id");

        if (productIdStr == null ||
                !productIdStr.matches("[0-9]+")) {
            throw new Exception("商品IDが正しくありません。");
        }

        int productId = Integer.parseInt(productIdStr);

        // 商品情報取得
        ProductDao productDao = new ProductDao();
        Product product = productDao.selectById(productId);

        if (product == null) {
            throw new Exception("商品が見つかりません。");
        }

        // 出品者ID取得
        int sellerId = product.getSeller_id();

        // 出品者か購入者か判定
        boolean isSeller = loginUserId == sellerId;

        // 購入者IDを決定
        int buyerId;

        if (isSeller) {

            // 出品者の場合は、画面から購入者IDを取得
            String buyerIdStr = request.getParameter("buyer_id");

            if (buyerIdStr == null ||
                    !buyerIdStr.matches("[0-9]+")) {
                throw new Exception("購入者IDが正しくありません。");
            }

            buyerId = Integer.parseInt(buyerIdStr);

            // 出品者自身を購入者として指定できない
            if (buyerId == sellerId) {
                throw new Exception("不正な購入者IDです。");
            }

        } else {

            // 購入者の場合はログインユーザー自身
            buyerId = loginUserId;
        }

        // メッセージ取得
        String content = request.getParameter("content");

        if (content == null || content.trim().isEmpty()) {
            throw new Exception("メッセージを入力してください。");
        }

        content = content.trim();

        if (content.length() > 500) {
            throw new Exception("メッセージは500文字以内で入力してください。");
        }

        // DAO
        OsagariChatDao chatDao = new OsagariChatDao();

        // 出品者の場合、返信先の購入者との会話が存在するか確認
        if (isSeller) {

            List<OsagariChat> existingChats =
                    chatDao.select(buyerId, productId);

            if (existingChats == null || existingChats.isEmpty()) {
                throw new Exception("この購入者とのチャットは存在しません。");
            }
        }
     // 取引完了後はメッセージ送信禁止
        if (product.getStatus() == "2") {
            request.getSession().setAttribute(
                "errorMessage",
                "この取引は完了しているため、メッセージを送信できません。"
            );

            response.sendRedirect(
                request.getContextPath()
                + "/scoremanager/main/AssignmentChat.action?product_id="
                + productId
                + "&buyer_id="
                + buyerId
            );
            return;
        }

        // チャット登録
        OsagariChat chat = new OsagariChat();

        // 購入者IDは常に会話の購入者
        chat.setBuyer_id(buyerId);

        // 商品ID
        chat.setProduct_id(productId);

        // 送信者IDはログインユーザー
        chat.setSender_id(loginUserId);

        // メッセージ本文
        chat.setContent(content);

        chatDao.insert(chat);

        // チャット画面へ戻る
        String redirectUrl =
                request.getContextPath()
                + "/scoremanager/main/AssignmentChat.action"
                + "?product_id=" + productId;

        // 出品者の場合は、選択中の購入者IDも引き継ぐ
        if (isSeller) {
            redirectUrl += "&buyer_id=" + buyerId;
        }

        response.sendRedirect(redirectUrl);
    }
}
