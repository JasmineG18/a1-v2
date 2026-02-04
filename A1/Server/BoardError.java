public enum BoardError {
    INVALID_FORMAT, OUT_OF_BOUNDS, COLOR_NOT_ALLOWED, COMPLETE_OVERLAP, PIN_NOT_FOUND, NO_NOTE_AT_POS;

    public BoardException ex() { return new BoardException("ERROR " + name()); }
    public String msg(String s) { return "ERROR " + name() + " " + s; }
}