package novabiblioteca.service;

import novabiblioteca.dao.AccountDAO;
import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.Lettore;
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
        
        LettoreRegistrato lettore = nuovoAccount.getLettoreRegistrato();
        
        if(lettore == null || lettore.getCodiceFiscale() == null || !Lettore.isCodiceFiscaleValido(lettore.getCodiceFiscale())) {
        	throw new IllegalArgumentException("Codice fiscale non valido");
        }
        
        if (lettore.getNome() == null || lettore.getNome().isBlank() || lettore.getCognome() == null || lettore.getCognome().isBlank()) {
            throw new IllegalArgumentException("Nome e cognome sono obbligatori.");
        }

        if (nuovoAccount.getEmail() == null) {
            throw new IllegalArgumentException("L'e-mail è obbligatoria.");
        }
        
        if(!nuovoAccount.getEmail().matches("^\\S+@\\S+\\.\\S+$")) {
        	throw new IllegalArgumentException("Inserire un e-mail valida.");
        }

        if (accountDAO.doExistEmail(nuovoAccount.getEmail())) {
            throw new IllegalStateException("Esiste già un account associato a questa e-mail.");
        }

        // Recupera il lettore tramite codice fiscale
        String codiceFiscale = lettore.getCodiceFiscale();

        // Verifica che il lettore non abbia già un account
        if (accountDAO.doExistAccountLettore(codiceFiscale)) {
            throw new IllegalStateException("Il lettore possiede già un account.");
        }

        String passwordTemporanea = generaPasswordTemporanea();

        nuovoAccount.setPassword(toHash(passwordTemporanea));
        nuovoAccount.setIsPasswordTemp(Boolean.TRUE);
        nuovoAccount.setIdAccount(0);

        accountDAO.doSaveOrUpdate(nuovoAccount);

        return passwordTemporanea;
    }
    
    public String registraLettore(String codiceFiscale, String email, String nome, String cognome) throws SQLException {
    	AccountLettore account = new AccountLettore(Boolean.TRUE, email, null);
    	account.setLettoreRegistrato(new LettoreRegistrato(codiceFiscale, nome, cognome));
    	return aggiungiAccount(account);
    }

    public Account modificaAccount(AccountLettore accountModificato) throws SQLException, IllegalArgumentException {
        if (accountModificato == null) throw new IllegalArgumentException("Account obbligatorio.");
        
        //Controllo sull'email dell'account modificato
        if (accountModificato.getEmail() == null || accountModificato.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'e-mail è obbligatoria.");
        }
        
        if (!accountModificato.getEmail().matches("^\\S+@\\S+\\.\\S+$")) {
            throw new IllegalArgumentException("Inserire un e-mail valida.");
        }
        
        //Recupero l'account esistente
        Account corrente = accountDAO.doRetrieveByKey(accountModificato.getIdAccount());
        if (!(corrente instanceof AccountLettore)) {
            throw new IllegalArgumentException("Account lettore non trovato.");
        }
        
        //Controlli sul lettore
        LettoreRegistrato lettore = accountModificato.getLettoreRegistrato();
        if(lettore == null) {
        	//Recupero il lettore dell'account esistente
        	lettore = ((AccountLettore) corrente).getLettoreRegistrato();
        	accountModificato.setLettoreRegistrato(lettore);
        }
        
        if(lettore == null || lettore.getCodiceFiscale() == null || !Lettore.isCodiceFiscaleValido(lettore.getCodiceFiscale())) {
        	throw new IllegalArgumentException("Codice fiscale non valido");
        }
        
        if (lettore.getNome() == null || lettore.getNome().isBlank() || lettore.getCognome() == null || lettore.getCognome().isBlank()) {
            throw new IllegalArgumentException("Nome e cognome sono obbligatori.");
        }
        
        //Controllo che l'e-mail non sia già utilizzata da un altro account
        if (accountDAO.doExistEmail(accountModificato.getEmail(), accountModificato.getIdAccount())) {
            throw new IllegalStateException("L'e-mail è già utilizzata da un altro account.");
        }
        
        accountDAO.doSaveOrUpdate(accountModificato);
        return accountModificato;
    }
    
    public LettoreRegistrato ricercaLettore(String codiceFiscale) throws SQLException {
        return accountDAO.doRetrieveLettoreByCodiceFiscale(codiceFiscale);
    }
    
    public AccountLettore ricercaAccountLettore(String codiceFiscale) throws SQLException {
        return accountDAO.doRetrieveByCodiceFiscale(codiceFiscale);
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

    public void impostaPassword(AccountLettore accLettore, String nuovaPassword) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (accLettore == null) throw new IllegalArgumentException("Account lettore obbligatorio.");
        if (nuovaPassword == null || nuovaPassword.length() <= 7) {
            throw new IllegalArgumentException("La nuova password deve contenere almeno 8 caratteri.");
        }
        if (!nuovaPassword.matches(".*\\d.*")) {
            throw new IllegalArgumentException("La nuova password deve contenere almeno un numero.");
        }
        AccountLettore account = accountDAO.doRetrieveLettoreAccountByKey(accLettore.getIdAccount());
        if (account == null) throw new IllegalArgumentException("Account lettore non trovato.");
        if (!Boolean.TRUE.equals(account.getIsPasswordTemp())) /* entra se isPasswordTemp=false*/ {
            throw new IllegalStateException("La password non è temporanea.");
        }
        account.setPassword(toHash(nuovaPassword));
        account.setIsPasswordTemp(Boolean.FALSE);
        accountDAO.doSaveOrUpdate(account);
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
