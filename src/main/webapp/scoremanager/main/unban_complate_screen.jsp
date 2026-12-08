
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>パパトークシステム｜BAN解除完了</title>

<style>
* {
    box-sizing: border-box;
}

body {
    margin: 0;
    padding: 0;
    background-color: #f5f3ed;
    font-family: "Yu Gothic", "Meiryo", sans-serif;
    color: #333;
}

.container {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    padding: 30px 20px;
}

.complete-card {
    width: 100%;
    max-width: 550px;
    padding: 45px 35px;
    background-color: #fff;
    border-radius: 12px;
    text-align: center;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.complete-icon {
    width: 75px;
    height: 75px;
    margin: 0 auto 25px;
    border-radius: 50%;
    background-color: #e8f3e9;
    color: #3b8050;
    font-size: 42px;
    font-weight: bold;
    line-height: 75px;
}

h1 {
    margin-bottom: 20px;
    color: #24476b;
    font-size: 25px;
}

.message {
    margin-bottom: 35px;
    color: #555;
    font-size: 16px;
    line-height: 1.8;
}

.button-area {
    display: flex;
    justify-content: center;
}

.back-button {
    display: inline-block;
    min-width: 240px;
    padding: 14px 25px;
    background-color: #24476b;
    color: white;
    border: none;
    border-radius: 8px;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    transition: 0.2s;
}

.back-button:hover {
    background-color: #193653;
}
</style>
</head>

<body>

<div class="container">

    <div class="complete-card">

        <div class="complete-icon">✓</div>

        <h1>BAN解除が完了しました</h1>

        <p class="message">
            対象ユーザーのBANを解除しました。<br>
            BAN履歴一覧から確認できます。
        </p>

        <div class="button-area">
            <form
                action="${pageContext.request.contextPath}/scoremanager/main/BanList.action"
                method="get">

                <button type="submit" class="back-button">
                    BAN履歴一覧に戻る
                </button>

            </form>
        </div>

    </div>

</div>

</body>
</html>
