package novabiblioteca.service;

import novabiblioteca.dao.AccountDAO;
import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.LettoreRegistrato;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.SQLException;

/** Servizio che applica le regole definite nell'interfaccia GestoreAccount dell'ODD. */
public class GestoreAccount {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALFABETO_PASSWORD = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int LUNGHEZZA_PASSWORD_TEMP = 14;
    private AccountDAO accountDAO;

    public GestoreAccount() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/NovaBibliotecaDB");
            this.accountDAO = new AccountDAO(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public String aggiungiAccount(AccountLettore nuovoAccount) throws SQLException {
        if (nuovoAccount == null) {
            throw new IllegalArgumentException("Account obbligatorio.");
        }

        if (nuovoAccount.getEmail() == null
                || nuovoAccount.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'e-mail è obbligatoria.");
        }

        if (accountDAO.doExistEmail(nuovoAccount.getEmail())) {
            throw new IllegalStateException("Esiste già un account associato a questa e-mail.");
        }

        if (nuovoAccount.getLettoreRegistrato() == null
                || nuovoAccount.getLettoreRegistrato().getCodiceFiscale() == null
                || nuovoAccount.getLettoreRegistrato().getCodiceFiscale().isBlank()) {
            throw new IllegalArgumentException("L'account deve essere associato a un lettore registrato.");
        }

        // Recupera il lettore tramite codice fiscale
        String codiceFiscale = nuovoAccount.getLettoreRegistrato().getCodiceFiscale();

        novabiblioteca.model.LettoreRegistrato lettore = accountDAO.doRetrieveLettoreByCodiceFiscale(codiceFiscale);

        if (lettore == null) {
            throw new IllegalArgumentException("Lettore non trovato.");
        }

        // Verifica che il lettore non abbia già un account
        if (accountDAO.doExistAccountLettore(codiceFiscale)) {
            throw new IllegalStateException("Il lettore possiede già un account.");
        }
        nuovoAccount.setLettoreRegistrato(lettore);
        String passwordTemporanea = generaPasswordTemporanea();

        nuovoAccount.setPassword(toHash(passwordTemporanea));
        nuovoAccount.setIsPasswordTemp(Boolean.TRUE);
        nuovoAccount.setIdAccount(0);

        accountDAO.doSaveOrUpdate(nuovoAccount);

        return passwordTemporanea;
    }

    public Account modificaAccount(AccountLettore accountModificato) throws SQLException, IllegalArgumentException {
        if (accountModificato == null) throw new IllegalArgumentException("Account obbligatorio.");
        if (accountModificato.getEmail() == null || accountModificato.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'e-mail è obbligatoria.");
        }
        Account corrente = accountDAO.doRetrieveByKey(accountModificato.getIdAccount());
        if (!(corrente instanceof AccountLettore)) {
            throw new IllegalArgumentException("Account lettore non trovato.");
        }
        if (accountDAO.doExistEmail(accountModificato.getEmail(), accountModificato.getIdAccount())) {
            throw new IllegalStateException("L'e-mail è già utilizzata da un altro account.");
        }
        if (accountModificato.getLettoreRegistrato() == null) {
            accountModificato.setLettoreRegistrato(((AccountLettore) corrente).getLettoreRegistrato());
        }
        accountDAO.doSaveOrUpdate(accountModificato);
        return accountModificato;
    }
    
    public LettoreRegistrato ricercaLettore(String codiceFiscale) throws SQLException {
        return accountDAO.doRetrieveLettoreByCodiceFiscale(codiceFiscale);
    }

    public String impostaPasswordTemp(AccountLettore lettore) throws SQLException, IllegalArgumentException {
        if (lettore == null) throw new IllegalArgumentException("Account lettore obbligatorio.");
        AccountLettore account = accountDAO.doRetrieveLettoreAccountByKey(lettore.getIdAccount());
        if (account == null) throw new IllegalArgumentException("Account lettore non trovato.");
        String passwordTemporanea = generaPasswordTemporanea();
        account.setPassword(toHash(passwordTemporanea));
        account.setIsPasswordTemp(Boolean.TRUE);
        accountDAO.doSaveOrUpdate(account);
        lettore.setPassword(passwordTemporanea);
        lettore.setIsPasswordTemp(Boolean.TRUE);
        return passwordTemporanea;
    }

    public boolean verificaAccount(String codiceFiscale) throws SQLException {
        return accountDAO.doExistAccountLettore(codiceFiscale);
    }

    public void impostaPassword(AccountLettore lettore, String nuovaPassword) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (lettore == null) throw new IllegalArgumentException("Account lettore obbligatorio.");
        if (nuovaPassword == null || nuovaPassword.length() <= 7) {
            throw new IllegalArgumentException("La nuova password deve contenere almeno 8 caratteri.");
        }
        AccountLettore account = accountDAO.doRetrieveLettoreAccountByKey(lettore.getIdAccount());
        if (account == null) throw new IllegalArgumentException("Account lettore non trovato.");
        if (!Boolean.TRUE.equals(account.getIsPasswordTemp())) /* entra se isPasswordTemp=false*/ {
            throw new IllegalStateException("La password non è temporanea.");
        }
        account.setPassword(nuovaPassword);
        account.setIsPasswordTemp(Boolean.FALSE);
        accountDAO.doSaveOrUpdate(account);
        lettore.setPassword(nuovaPassword);
        lettore.setIsPasswordTemp(Boolean.FALSE);
        //lettore e' l'oggetto gia' presente nella sessione dell'utente? per questo viene modificato anche questo oltre ad account?
    }

    public Account verificaCredenziali(String email, String password) throws SQLException {
        if (email == null || password == null) return null;
        return accountDAO.doRetrieveByLogin(email, toHash(password));
    }

    private String generaPasswordTemporanea() {
        StringBuilder password = new StringBuilder(LUNGHEZZA_PASSWORD_TEMP);
        for (int i = 0; i < LUNGHEZZA_PASSWORD_TEMP; i++) {
            password.append(ALFABETO_PASSWORD.charAt(RANDOM.nextInt(ALFABETO_PASSWORD.length())));
        }
        return password.toString();
    }
    
    private String toHash(String password) {
		String hashString = null;
		try {
			java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-512");
			byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
			hashString = "";
			for (int i = 0; i < hash.length; i++) {
				hashString += Integer.toHexString((hash[i] & 0xFF) | 0x100).substring(1, 3);
			}
		} catch (java.security.NoSuchAlgorithmException e) {
			System.out.println(e);
		}
		return hashString;
	}
}
