
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class SubscriptionDAO extends Dao {

    // サブスク登録・更新
    public int insert(int user_id, int plan) throws Exception {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end_date;

        // プランの契約期間を取得
        switch (plan) {
            case 1:
                end_date = now.plusDays(1);
                break;
            case 2:
                end_date = now.plusMonths(1);
                break;
            case 3:
                end_date = now.plusMonths(3);
                break;
            default:
                throw new IllegalArgumentException("不正なプランです");
        }

        String selectSql =
            "SELECT end_date FROM subscriptions " +
            "WHERE user_id = ? " +
            "ORDER BY end_date DESC";

        String updateSql =
            "UPDATE subscriptions " +
            "SET start_date = ?, end_date = ? " +
            "WHERE user_id = ?";

        String insertSql =
            "INSERT INTO subscriptions " +
            "(user_id, start_date, end_date) " +
            "VALUES (?, ?, ?)";

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {

                LocalDateTime currentEndDate = null;

                // 既存契約を確認
                try (PreparedStatement st =
                        con.prepareStatement(selectSql)) {

                    st.setInt(1, user_id);

                    try (ResultSet rs = st.executeQuery()) {

                        if (rs.next()) {
                            Timestamp timestamp =
                                rs.getTimestamp("end_date");

                            if (timestamp != null) {
                                currentEndDate = timestamp.toLocalDateTime();
                            }
                        }
                    }
                }

                // 既存契約がある場合
                if (currentEndDate != null) {

                    // 契約中なら終了日時から延長
                    if (currentEndDate.isAfter(now)) {
                        end_date = currentEndDate;
                    }

                    switch (plan) {
                        case 1:
                            end_date = end_date.plusDays(1);
                            break;
                        case 2:
                            end_date = end_date.plusMonths(1);
                            break;
                        case 3:
                            end_date = end_date.plusMonths(3);
                            break;
                    }

                    try (PreparedStatement st =
                            con.prepareStatement(updateSql)) {

                        st.setTimestamp(1, Timestamp.valueOf(now));
                        st.setTimestamp(2, Timestamp.valueOf(end_date));
                        st.setInt(3, user_id);

                        int result = st.executeUpdate();

                        con.commit();
                        return result;
                    }

                } else {

                    // 初回登録
                    try (PreparedStatement st =
                            con.prepareStatement(insertSql)) {

                        st.setInt(1, user_id);
                        st.setTimestamp(2, Timestamp.valueOf(now));
                        st.setTimestamp(3, Timestamp.valueOf(end_date));

                        int result = st.executeUpdate();

                        con.commit();
                        return result;
                    }
                }

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        }
    }

    // サブスク加入確認
    public boolean select(int user_id) throws Exception {

        String sql =
            "SELECT COUNT(*) FROM subscriptions " +
            "WHERE user_id = ? " +
            "AND start_date <= CURRENT_TIMESTAMP " +
            "AND end_date >= CURRENT_TIMESTAMP";

        try (Connection con = getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, user_id);

            try (ResultSet rs = st.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }
 // 現在有効な契約の終了日時を取得
    public LocalDateTime selectEndDate(int user_id) throws Exception {

        String sql = "SELECT end_date FROM subscriptions "
                   + "WHERE user_id = ? "
                   + "AND start_date <= CURRENT_TIMESTAMP "
                   + "AND end_date >= CURRENT_TIMESTAMP";

        try (Connection con = getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, user_id);

            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return rs.getTimestamp("end_date").toLocalDateTime();
                }
            }
        }

        return null;
    }
}
