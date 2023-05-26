package database;

import java.io.*;  //내가 추가한거
import java.util.ArrayList;  // 추가한
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.function.Predicate;

class TableImpl implements Table{
    //field
    private final String tableName;
    ArrayList<Column> columns = new ArrayList<>();

    // constructor
    TableImpl(){this.tableName = null;}
    TableImpl(String tableName){this.tableName = tableName;}

    /**
     * counting longest length
     * @param column
     * @return param's length
     */
    int getWordLength(ColumnImpl column) {
        int nullCount = 0;
        int length = column.getHeader().length();

        for (String str : column.col) {
            if (str != null && str.length() > length)
                length = str.length();
            if (str == null)
                nullCount++;
        }
        if (nullCount>0 && length < 4)
            length = 4;

        return length;

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TableImpl table = (TableImpl) o;
        return Objects.equals(tableName, table.tableName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tableName);
    }

    @Override
    public String getName() {
        return tableName;
    }

    @Override
    public String toString() {
        return "<database." + "Table@"+ Integer.toHexString(this.hashCode()) +">";
    }

    @Override
    public void show() {
        StringBuffer[] string = new StringBuffer[getRowCount()+1];
        for (int i=0 ; i<getRowCount()+1; i++){
            string[i] = new StringBuffer();
        }
        for (int j = 0; j<getColumnCount(); j++){
            int length = getWordLength((ColumnImpl) (columns.get(j)));
            string[0].append(String.format(" %" + length+"s |",columns.get(j).getHeader()));
            for (int i =1; i< getRowCount()+1; i++){
                string[i].append(String.format(" %" + length + "s |",columns.get(j).getValue(i-1)));
            }
        }

        for (StringBuffer s : string)
            System.out.println(s.toString());
    }

    @Override
    public void describe() {
        System.out.println(this);
        StringBuffer[] string = new StringBuffer[getColumnCount()+1];
        for (int i=0; i<getColumnCount()+1; i++)
            string[i] = new StringBuffer();
        int n = getRowCount()-1;
        System.out.println("RangeIndex : " + getRowCount() + " entries, 0 to " + n);
        System.out.println("Data columns (total " + getColumnCount() + " columns):");
//        find longest col.header().length
        int length = columns.get(0).getHeader().length();
        for (int i=1; i<getColumnCount() ; i++) {
            if (length < columns.get(i).getHeader().length())
                length = columns.get(i).getHeader().length();
        }
        string[0].append(String.format("# | %"+length+"s |Non-Null Count |Dtype","Column"));
        for (int i=0; i<getColumnCount(); i++){
            string[i+1].append(String.format(i+" | %"+length+"s",columns.get(i).getHeader()));
            string[i+1].append(String.format(" |%5d non-null |",columns.get(i).count()-columns.get(i).getNullCount()));
        }
        for (int i=0; i<getColumnCount(); i++){
            if (columns.get(i).isNumericColumn()){
                string[i+1].append("int");
            } else string[i+1].append("String");
        }
        for (StringBuffer s : string)
            System.out.println(s.toString());
    }

    @Override
    public Table head() {
        return head(5);
    }

    @Override
    public Table head(int lineCount) {
        TableImpl headTable = new TableImpl();

        for (int i = 0; i < getColumnCount(); i++) {
            ColumnImpl column = (ColumnImpl) columns.get(i);
            ColumnImpl headColumn = new ColumnImpl(column.getHeader());

            for (int j = 0; j < lineCount && j < column.count(); j++) {
                headColumn.col.add(column.getValue(j));
            }
            headTable.columns.add(headColumn);
        }

        return headTable;
    }

    @Override
    public Table tail() {
        return tail(5);
    }

    @Override
    public Table tail(int lineCount) {
        TableImpl tailTable = new TableImpl();
        for (int i = 0; i<getColumnCount(); i++){
            ColumnImpl column = (ColumnImpl) columns.get(i);
            ColumnImpl tailColumn = new ColumnImpl(column.getHeader());

            if (lineCount>column.count())
                lineCount = column.count();
            for (int j = column.count()-lineCount; j< column.count()    ; j++){
                tailColumn.col.add(column.getValue(j));
            }
            tailTable.columns.add(tailColumn);
        }
        return tailTable;
    }

    @Override
    public Table selectRows(int beginIndex, int endIndex) {
        TableImpl newTable = new TableImpl();
        for (int i = 0; i < getColumnCount() ; i++){
            ColumnImpl column = (ColumnImpl) columns.get(i);
            ColumnImpl newColumn = new ColumnImpl(column.getHeader());

            for (int j = beginIndex; j<endIndex; j++){
                newColumn.col.add(column.getValue(j));
            }
            newTable.columns.add(newColumn);
        }
        return newTable;
    }

    @Override
    public Table selectRowsAt(int... indices) {
        TableImpl newTable = new TableImpl();
        for (int i=0; i<getColumnCount(); i++){
            ColumnImpl column= (ColumnImpl) columns.get(i);
            ColumnImpl newColumn = new ColumnImpl(column.getHeader());

            for (int j : indices){
                newColumn.col.add(column.getValue(j));
            }
            newTable.columns.add(newColumn);
        }
        return newTable;
    }

    @Override
    public Table selectColumns(int beginIndex, int endIndex) {
        TableImpl newTable = new TableImpl();
        for (int i=0; i<endIndex; i++){
            ColumnImpl column = (ColumnImpl) columns.get(i);
            ColumnImpl newColumn = new ColumnImpl(column.getHeader());

            for (int j=0; j<column.count();j++){
                newColumn.col.add(column.getValue(j));
            }
            newTable.columns.add(newColumn);
        }
        return newTable;
    }

    @Override
    public Table selectColumnsAt(int... indices) {
        TableImpl newTable = new TableImpl();
        for (int i : indices){
            ColumnImpl column = (ColumnImpl) columns.get(i);
            ColumnImpl newColumn = new ColumnImpl(column.getHeader());

            for (int j =0 ; j<column.count();j++){
                newColumn.col.add(column.getValue(j));
            }
            newTable.columns.add(newColumn);
        }
        return newTable;
    }

    @Override
    public <T> Table selectRowsBy(String columnName, Predicate<T> predicate) {
        return null;
    }

    @Override
    public Table sort(int byIndexOfColumn, boolean isAscending, boolean isNullFirst) {
        return null;
    }

    @Override
    public int getRowCount() {
        return columns.get(0).count();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Column getColumn(int index) {
        return columns.get(index);
    }

    @Override
    public Column getColumn(String name) {

        return null;
    }

    @Override
    public Table crossJoin(Table rightTable) {
        return null;
    }

    @Override
    public Table innerJoin(Table rightTable, List<JoinColumn> joinColumns) {
        return null;
    }

    @Override
    public Table outerJoin(Table rightTable, List<JoinColumn> joinColumns) {
        return null;
    }

    @Override
    public Table fullOuterJoin(Table rightTable, List<JoinColumn> joinColumns) {
        return null;
    }
}