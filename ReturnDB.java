
import java.util.ArrayList;

/**
 * 반납 데이터베이스 클래스
 *
 * @author (2025320070 복창희)
 * @version (2026.12.09)
 */
public class ReturnDB
{
    private ArrayList<Return> returnList = new ArrayList<>();

    /**
     * 반납 객체 저장 메소드
     *
     * @param returned (반납 객체)
     */
    public void save(Return returned)
    {
        returnList.add(returned);
    }

    /**
     * 전체 반납 기록을 반환하는 메소드
     *
     * @return 반납 기록 목록
     */
    public ArrayList<Return> getReturnList()
    {
        return returnList;
    }
}
