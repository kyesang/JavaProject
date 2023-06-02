package database;

import java.io.*;
import java.sql.Array;
import java.util.*;

public class Database {
    // 테이블명이 같으면 같은 테이블로 간주된다.
    private static final Set<Table> tables = new HashSet<>();

    // 테이블 이름 목록을 출력한다.
    public static void showTables() {
        for (Table table: tables) {
            System.out.println(table.getName());
        }
    }

    /**
     * 파일로부터 테이블을 생성하고 table에 추가한다.
     *
     * @param csv 확장자는 csv로 가정한다.
     *            파일명이 테이블명이 된다.
     *            csv 파일의 1행은 컬럼명으로 사용한다.
     *            csv 파일의 컬럼명은 중복되지 않는다고 가정한다.
     *            컬럼의 데이터 타입은 int 아니면 String으로 판정한다.
     *            String 타입의 데이터는 ("), ('), (,)는 포함하지 않는 것으로 가정한다.
     */
    public static void createTable(File csv) throws FileNotFoundException {
        // set Table name
        String tableName = csv.getName();
        String[] name = tableName.split("\\.");
        TableImpl table = new TableImpl(name[0]);

        // set first column
        Scanner s = new Scanner(csv);
        String line = null;
        line = s.nextLine();
        String[] info = line.split(",");
        for(String tmp: info){
           ColumnImpl column = new ColumnImpl(tmp);
           table.columns.add(column);
        }

        //set rest of the column
        while (s.hasNextLine()){
            line = s.nextLine();
            String[] data = line.split(",");
            for (int i=0 ; i<info.length; i++){
                try {
                    if (data[i].equals("")) ((ColumnImpl) (table.getColumn(i))).col.add(null);
                    else ((ColumnImpl) (table.getColumn(i))).col.add(data[i]);
                } catch (ArrayIndexOutOfBoundsException e ){ ((ColumnImpl) (table.getColumn(i))).col.add(null);}
            }
        }

        tables.add(table);
    }

    // tableName과 테이블명이 같은 테이블을 리턴한다. 없으면 null 리턴.
    public static Table getTable(String tableName) {
        for (Table t : tables){
            if (tableName.equals(t.getName()))
                return t;
        }
        return null;
    }

    /**
     * @return 정렬된 새로운 Table 객체를 반환한다. 즉, 첫 번째 매개변수 Table은 변경되지 않는다.
     * @param byIndexOfColumn 정렬 기준 컬럼, 존재하지 않는 컬럼 인덱스 전달시 예외 발생시켜도 됨.
     */
    public static Table sort(Table table, int byIndexOfColumn, boolean isAscending, boolean isNullFirst) {
        // 새로운 테이블을 생성합니다.
        Table sortedTable = new TableImpl(table.getName());

        // 지정된 열을 기준으로 정렬하기 위해 해당 열을 가져옵니다.
        Column columnToSort = table.getColumn(byIndexOfColumn);

        // 해당 열의 값을 담고 있는 리스트를 생성합니다.
        List<String> columnValues = new ArrayList<>();
        for (int i = 0; i < columnToSort.count(); i++) {
            columnValues.add(columnToSort.getValue(i));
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

        // 정렬된 인덱스를 저장할 리스트를 생성합니다.
        List<Integer> sortedIndices = new ArrayList<>();
        for (int i = 0; i < table.getRowCount(); i++) {
            sortedIndices.add(i);
        }

        // 인덱스를 정렬 기준에 따라 정렬합니다.
        sortedIndices.sort((index1, index2) -> comparator.compare(columnValues.get(index1), columnValues.get(index2)));

        // 정렬된 인덱스를 기준으로 모든 열의 값을 재정렬합니다.
        for (int i = 0; i < table.getColumnCount(); i++) {
            Column column = table.getColumn(i);
            ArrayList<String> values = new ArrayList<>();
            for (int j = 0; j < table.getRowCount(); j++) {
                values.add(column.getValue(sortedIndices.get(j)));
            }
            Column sortedColumn = new ColumnImpl(column.getHeader());
            ((ColumnImpl) sortedColumn).addAll(values);
            ((TableImpl) sortedTable).addColumn(sortedColumn);
        }

        return sortedTable;  // 새로운 정렬된 테이블을 반환합니다.
    }
}

