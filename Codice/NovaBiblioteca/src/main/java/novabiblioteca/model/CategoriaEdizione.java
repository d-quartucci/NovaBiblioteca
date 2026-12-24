package novabiblioteca.model;

public enum CategoriaEdizione {
	NARRATIVA("Narrativa e classici"),
	GIALLO_THRILLER("Gialli e thriller"),
	FANTASTICO("Fantasy, fantascienza e horror"),
	RAGAZZI("Bambini e ragazzi"),
	FUMETTI("Fumetti"),
	POESIA_TEATRO("Poesia e teatro"),
	BIOGRAFIA_STORIA("Storia e biografie"),
	SCIENZE_UMANE("Filosofia, psicologia e società"),
	SCIENZA_TECNOLOGIA("Scienza e tecnologia"),
	ARTE("Arte"),
	TEMPO_LIBERO("Cucina, viaggi e hobby"),
    ALTRO("Altro");

	private final String etichetta;

	CategoriaEdizione(String etichetta) {
		this.etichetta = etichetta;
	}

	@Override
    public String toString() {
    	return etichetta;
    }
}