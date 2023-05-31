package database;

import java.lang.reflect.Array;
import java.util.*;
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

    void addColumn(Column column){
        columns.add(column);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        TableImpl otherTable = (TableImpl) obj;

        if (!tableName.equals(otherTable.tableName)) {
            return false;
        }

        if (columns.size() != otherTable.columns.size()) {
            return false;
        }

        for (int i = 0; i < columns.size(); i++) {
            if (!columns.get(i).equals(otherTable.columns.get(i))) {
                return false;
            }
        }

        return true;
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
        TableImpl selectRowsByTable = new TableImpl();
        ArrayList<Column> selectRowsByList = new ArrayList<>();
        int index = -1;
        for (int i=0; i<getColumnCount(); i++){
            if (columns.get(i).getHeader().equals(columnName)) {
                index = i;
                break;
            }
        }
        if (index == -1){
            System.out.println("해당하는 index가 존재하지 않습니다");
            return null;
        }
        for (int i= 0; i<getColumnCount(); i++){
            ColumnImpl column = new ColumnImpl(columns.get(i).getHeader());
            for (int j =0; j<getRowCount(); j++){
                Object value = columns.get(index).getValue(j);
                try {
                    if (predicate.test((T) value)) {
                        if (i == index)
                            column.col.add(columns.get(index).getValue(j));
                        else
                            column.col.add(columns.get(i).getValue(j));
                    }
                } catch (ClassCastException e){
                    value = columns.get(index).getValue(j, Integer.class);
                    if (predicate.test((T) value)) {
                        if (i == index)
                            column.col.add(columns.get(index).getValue(j));
                        else
                            column.col.add(columns.get(i).getValue(j));
                    }
                }
            }
            selectRowsByList.add(column);
        }

        selectRowsByTable.columns = selectRowsByList;
        return selectRowsByTable;
    }

    @Override
    public Table sort(int byIndexOfColumn, boolean isAscending, boolean isNullFirst) {

        // byIndexOfColumn 의 열 가져오기
        Column columnToSort = columns.get(byIndexOfColumn);

        // 정렬에 사용할 임시 리스트를 생성
        ArrayList<String> tempValues = new ArrayList<>();
        for (int i = 0; i < columnToSort.count(); i++) {
            tempValues.add(columnToSort.getValue(i));
        }

        // 정렬 기준에 따라 비교자를 생성합니다.
        Comparator<String> comparator = (value1, value2) -> {
            if (isNullFirst) {
                if (value1 == null && value2 == null) {
                    return 0;
                } else if (value1 == null) {
                    return -1;
                } else if (value2 == null) {
                    return 1;
                }
            } else {
                if (value1 == null && value2 == null) {
                    return 0;
                } else if (value1 == null) {
                    return 1;
                } else if (value2 == null) {
                    return -1;
                }
            }

            // 정렬 기준에 따라 비교합니다.
            int result = value1.compareTo(value2);
            return isAscending ? result : -result;
        };

        // 정렬에 사용할 인덱스 배열을 생성합니다.
        int[] indices = new int[columnToSort.count()];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }

        // 인덱스를 기준으로 정렬합니다.
        for (int i = 0; i < indices.length - 1; i++) {
            for (int j = i + 1; j < indices.length; j++) {
                String value1 = tempValues.get(indices[i]);
                String value2 = tempValues.get(indices[j]);

                if (comparator.compare(value1, value2) > 0) {
                    // 인덱스를 교환합니다.
                    int temp = indices[i];
                    indices[i] = indices[j];
                    indices[j] = temp;
                }
            }
        }

        // 모든 열을 재정렬합니다.
        for (int i = 0; i < columns.size(); i++) {
            ColumnImpl column = (ColumnImpl)columns.get(i);
            ArrayList<String> sortedValues = new ArrayList<>();
            for (int j = 0; j < indices.length; j++) {
                sortedValues.add(column.getValue(indices[j]));
            }
            column.clear();
            column.addAll(sortedValues);
        }

        return this;  // 원본 테이블을 반환합니다.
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
        for (Column column : columns){
            if (column.getHeader().equals(name))
                return column;
        }
        return null;
    }

    @Override
    public Table crossJoin(Table rightTable) {
        ArrayList<Column> crossJoinList = new ArrayList<>();
        TableImpl crossJoinedTable = new TableImpl(this.getName() + " x " + rightTable.getName());
        for (int i =0 ;i < getColumnCount() ; i++){
            ColumnImpl tempColumn = new ColumnImpl(tableName+"."+columns.get(i).getHeader());
            for (int j =0;j<getRowCount(); j++){
                for (int k = 0; k< rightTable.getRowCount(); k++){
                    tempColumn.col.add(columns.get(i).getValue(j));
                }
            }
            crossJoinList.add(tempColumn);
        }
        for (int k =0 ; k<rightTable.getColumnCount(); k++){
            ColumnImpl tempColumn = new ColumnImpl(rightTable.getName()+ "." + ((TableImpl)rightTable).columns.get(k).getHeader());
            for (int i =0 ; i < getRowCount(); i++){
                for (int j=0; j<rightTable.getRowCount(); j++){
                    tempColumn.col.add(((TableImpl)rightTable).columns.get(k).getValue(j));
                }
            }
            crossJoinList.add(tempColumn);
        }
        crossJoinedTable.columns = crossJoinList;
        return crossJoinedTable;
    }

    @Override
    public Table innerJoin(Table rightTable, List<JoinColumn> joinColumns) {
        TableImpl innerJoinTable = new TableImpl();
        Table crossJoinTable = crossJoin(rightTable);
        boolean[] compare = new boolean[crossJoinTable.getRowCount()];
        Arrays.fill(compare, true);
        for (JoinColumn joinColumn : joinColumns) {
            int leftIndex = 0;
            int rightIndex = 0;
            for (int j = 0; j < getColumnCount(); j++) {
                if (columns.get(j).getHeader().equals(joinColumn.getColumnOfThisTable()))
                    leftIndex = j;
            }
            for (int j = 0; j < rightTable.getColumnCount(); j++) {
                if (rightTable.getColumn(j).getHeader().equals(joinColumn.getColumnOfAnotherTable()))
                    rightIndex = j + getColumnCount();
            }

            for (int j = 0; j < crossJoinTable.getRowCount(); j++) {
                if (!crossJoinTable.getColumn(leftIndex).getValue(j).equals(crossJoinTable.getColumn(rightIndex).getValue(j)))
                    compare[j] = false;
            }
        }
        ArrayList<Column> innerJoinList = new ArrayList<>();
        for (int i =0 ; i<crossJoinTable.getColumnCount(); i++){
            ColumnImpl column = new ColumnImpl(crossJoinTable.getColumn(i).getHeader());
            for (int j= 0; j<crossJoinTable.getRowCount(); j++){
                if (compare[j]){
                    column.col.add(crossJoinTable.getColumn(i).getValue(j));
                }
            }
            innerJoinList.add(column);
        }
        innerJoinTable.columns = innerJoinList;
        return innerJoinTable;
    }


    @Override
    public Table outerJoin(Table rightTable, List<JoinColumn> joinColumns) {
        TableImpl outerJoinTable = new TableImpl();
        Table crossJoinTable = crossJoin(rightTable);
        int[] compare = new int[crossJoinTable.getRowCount()];
        Arrays.fill(compare, 1);
        for (JoinColumn joinColumn : joinColumns) {
            int leftIndex = 0;
            int rightIndex = 0;
            for (int j = 0; j < getColumnCount(); j++) {
                if (columns.get(j).getHeader().equals(joinColumn.getColumnOfThisTable()))
                    leftIndex = j;
            }
            for (int j = 0; j < rightTable.getColumnCount(); j++) {
                if (rightTable.getColumn(j).getHeader().equals(joinColumn.getColumnOfAnotherTable()))
                    rightIndex = j + getColumnCount();
            }

            for (int j = 0; j < crossJoinTable.getRowCount(); j++) {
                if (crossJoinTable.getColumn(leftIndex).getValue(j)==null || crossJoinTable.getColumn(rightIndex).getValue(j)==null)
                    compare[j] = -1;
                else if (!crossJoinTable.getColumn(leftIndex).getValue(j).equals(crossJoinTable.getColumn(rightIndex).getValue(j)))
                    compare[j] = 0;
            }
        }

        ArrayList<Column> outerJoinList = new ArrayList<>();
        for (int i =0 ; i<crossJoinTable.getColumnCount(); i++){
            ColumnImpl column = new ColumnImpl(crossJoinTable.getColumn(i).getHeader());
            for (int j= 0; j<crossJoinTable.getRowCount(); j++){
                if (compare[j]==1){
                    column.col.add(crossJoinTable.getColumn(i).getValue(j));
                }
            }
            for (int j = 0; j< crossJoinTable.getRowCount(); j++){
                if (compare[j] == -1){
                    if (i<getColumnCount()) {
                        column.col.add(crossJoinTable.getColumn(i).getValue(j));
                        j=j+ rightTable.getRowCount()-1;
                    }
                    else {
                        column.col.add(null);
                        j=j+rightTable.getRowCount()-1;
                    }
                }
            }
            outerJoinList.add(column);
        }
        outerJoinTable.columns = outerJoinList;
        return outerJoinTable;
    }

    @Override
    public Table fullOuterJoin(Table rightTable, List<JoinColumn> joinColumns) {
        TableImpl fullOuterJoinTable = new TableImpl();
        Table crossJoinTable = crossJoin(rightTable);
        int[] compare = new int[crossJoinTable.getRowCount()];
        boolean[] rightCompare = new boolean[rightTable.getRowCount()];
        Arrays.fill(rightCompare,false);
        Arrays.fill(compare, 1);
        for (JoinColumn joinColumn : joinColumns) {
            int leftIndex = 0;
            int rightIndex = 0;
            for (int j = 0; j < getColumnCount(); j++) {
                if (columns.get(j).getHeader().equals(joinColumn.getColumnOfThisTable()))
                    leftIndex = j;
            }
            for (int j = 0; j < rightTable.getColumnCount(); j++) {
                if (rightTable.getColumn(j).getHeader().equals(joinColumn.getColumnOfAnotherTable()))
                    rightIndex = j + getColumnCount();
            }

            for (int j = 0; j < crossJoinTable.getRowCount(); j++) {
                if (crossJoinTable.getColumn(leftIndex).getValue(j)==null || crossJoinTable.getColumn(rightIndex).getValue(j)==null)
                    compare[j] = -1;
                else if (!crossJoinTable.getColumn(leftIndex).getValue(j).equals(crossJoinTable.getColumn(rightIndex).getValue(j)))
                    compare[j] = 0;
            }
        }

        ArrayList<Column> fullOuterJoinList = new ArrayList<>();
        for (int i =0 ; i<crossJoinTable.getColumnCount(); i++){
            ColumnImpl column = new ColumnImpl(crossJoinTable.getColumn(i).getHeader());
            for (int j= 0; j<crossJoinTable.getRowCount(); j++){
                if (compare[j]==1){
                    column.col.add(crossJoinTable.getColumn(i).getValue(j));
                    rightCompare[j% rightTable.getRowCount()] = true;
                }
            }
            for (int j = 0; j< crossJoinTable.getRowCount(); j++){
                System.out.println(j);
                if (compare[j] == -1 ){
                    if (i<getColumnCount()) {
                        column.col.add(crossJoinTable.getColumn(i).getValue(j));
                        j=j+rightTable.getRowCount()-1;
                    }
                    else {
                        column.col.add(null);
                        j=j+rightTable.getRowCount()-1;
                    }
                }
            }
            for (int j=0; j<rightTable.getRowCount(); j++){
                if (!rightCompare[j]){
                    if (i<getColumnCount())
                        column.col.add(null);
                    else{
                        column.col.add(rightTable.getColumn(i-getColumnCount()).getValue(j));
                    }
                }
            }

            fullOuterJoinList.add(column);
        }
        fullOuterJoinTable.columns = fullOuterJoinList;
        return fullOuterJoinTable;
    }
}