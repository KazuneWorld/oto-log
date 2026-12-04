package com.example.webapp.service;

import java.security.SecureRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.webapp.entity.User;
import com.example.webapp.mapper.UserMapper;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int USER_ID_LENGTH = 12;
    private static final int FRIEND_CODE_LENGTH = 8;
    private static final SecureRandom random = new SecureRandom();

    // ユーザー登録
    public void insert(User user) {
        //ランダムにユーザーIDを生成(重複チェック付き)
        user.setUserId(generateUniqueUserId());
        //ランダムにフレンドコードを生成(重複チェック付き)
        user.setFriendCode(generateUniqueFriendCode());
        //パスワードをハッシュ化
        user.setUserPassHash(passwordEncoder.encode(user.getUserPass()));
        //ユーザー情報をDBに登録
        userMapper.insert(user);
    }

    // メールアドレスが既に使われているか確認する
    public boolean isEmailTaken(String userEmail) {
        return userMapper.existsByEmail(userEmail);
    }

    // ログイン用ユーザーIDが既に使われているか確認する
    public boolean isLoginIdTaken(String userLoginId) {
        return userMapper.existsByLoginId(userLoginId);
    }

    //指定した桁数のランダムな文字列を生成
    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    //重複しないユーザーIDを生成
    private String generateUniqueUserId() {
        String userId;
        do {
            userId = generateRandomString(USER_ID_LENGTH);
        } while (userMapper.existsByUserId(userId));
        return userId;
    }

    //重複しないフレンドコードを生成
    private String generateUniqueFriendCode() {
        String friendCode;
        do {
            friendCode = generateRandomString(FRIEND_CODE_LENGTH);
        } while (userMapper.existsByFriendCode(friendCode));
        return friendCode;
    }

    // ログインIDまたはメールアドレスからユーザー情報を取得
    public User findByLoginValue(String loginValue) {
        return userMapper.findByLoginValue(loginValue);
    }

    // 内部ユーザーIDからユーザー情報を取得
    public User findById(String userId) {   
        return userMapper.findById(userId);
    }

    // ユーザー情報変更
    public void update(User user, boolean changePassword) {
        if (changePassword) {
            user.setUserPass(passwordEncoder.encode(user.getUserPass()));
        } else {
            user.setUserPass(user.getUserPassHash());
        }

        userMapper.update(user);
    }

    public String updateAccount(
        String loginUserId,
        String username,
        String email,
        String loginid,
        String currentPassword,
        String newPassword,
        String passwordConfirm) {

        // ログイン中のユーザー情報を取得
        User currentUser = userMapper.findById(loginUserId);

        // パスワードを変更する場合のみ現在のパスワードを確認
        boolean changePassword =
                newPassword != null && !newPassword.isBlank();
        if (changePassword && (currentPassword == null || currentPassword.isBlank()
                || !passwordEncoder.matches(
                        currentPassword,
                        currentUser.getUserPassHash()))) {

            return "現在のパスワードが正しくありません。";
        }

        // 新しいパスワードを入力した場合のみ確認用パスワードと照合
        if (changePassword && !newPassword.equals(passwordConfirm)) {

            return "新しいパスワードが一致しません。";
        }

        // ログインIDの重複チェック（自分自身は除外）
        if (!loginid.equals(currentUser.getUserLoginId())
                && isLoginIdTaken(loginid)) {

            return "このログインIDは既に使用されています。";
        }

        // メールアドレスの重複チェック（自分自身は除外）
        if (!email.equals(currentUser.getUserEmail())
                && isEmailTaken(email)) {

            return "このメールアドレスは既に使用されています。";
        }

        // 変更するユーザー情報を設定
        currentUser.setUserNickname(username);
        currentUser.setUserLoginId(loginid);
        currentUser.setUserEmail(email);

        if (changePassword) {
            currentUser.setUserPass(newPassword);
        }

        // DBを更新
        update(currentUser, changePassword);
        return null;
    }
}