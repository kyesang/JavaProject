package database;

import java.util.ArrayList;

class ColumnImpl implements Column{

    //field
    ArrayList<String> col = new ArrayList<>();
    private final String header;

    //constructor
    ColumnImpl (String header){
        this.header = header;
    }
    @Override
    public String getHeader() {
        return header;
    }

    @Override
    public String getValue(int index) {
        return col.get(index);
    }

    public void clear(){
        col.clear();
    }

    public void addAll(ArrayList<String> values){
        col.addAll(values);
    }

    @Override
    public <T extends Number> T getValue(int index, Class<T> t) throws NumberFormatException{
        String s = col.get(index);
        if (s == null) return t.cast("null");
        if (t == Integer.class) return t.cast(Integer.parseInt(s));
        else if (t == Double.class) return t.cast(Double.parseDouble(s));
        else if (t == Long.class) return t.cast(Long.parseLong(s));
        return null;
    }

    @Override
    public void setValue(int index, String value) {
        col.set(index,value);
    }

    @Override
    public void setValue(int index, int value) {
        col.set(index, Integer.toString(value));
    }

    @Override
    public int count() {
        return col.size();
    }

    @Override
    public void show() {
    }

    @Override
    public boolean isNumericColumn() {
        for (String str : col){
            if (str != null) {
                try {
                    Double.parseDouble(str);
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public long getNullCount() {
        long nullCount = 0;
        for (int i=0; i<count(); i++) {
            if (col.get(i) == null)
                nullCount++;
        }
        return nullCount;
    }

}
