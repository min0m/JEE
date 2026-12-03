package tn.esen.jee.service;

import org.mindrot.jbcrypt.BCrypt;
import tn.esen.jee.dao.UserDao;
import tn.esen.jee.model.AppUser;

public class AuthService {
    private static final AuthService INSTANCE = new AuthService();
    private AuthService() {}
    public static AuthService getInstance() { return INSTANCE; }

    public AppUser authenticate(String login, String password) {
        if (login == null || password == null) {
            return null;
        }
        AppUser user = UserDao.getInstance().findByLogin(login.trim());
        if (user == null || !user.isActive() || !BCrypt.checkpw(password, user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }
}
