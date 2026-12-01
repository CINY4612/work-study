package dev.workhard.jdbcversion;

import java.util.Set;

/** 버전 문자열만 보고 격리 수준 변수 이름을 고르는 드라이버를 흉내 낸다. */
public class FakeDriver {

    /** 서버가 알려준 버전과 실제로 가진 변수 목록 */
    public record ServerInfo(String advertisedVersion, Set<String> variables) {}

    static String variableFor(String advertisedVersion) {
        // 맨 앞 숫자만 본다. 5 -> 옛 이름, 8 이상 -> 새 이름 (단순화)
        int major = Integer.parseInt(advertisedVersion.split("\\.")[0]);
        return major >= 8 ? "transaction_isolation" : "tx_isolation";
    }

    /** 접속하며 변수를 조회한다. 서버에 없으면 실패한다. */
    public static String connect(ServerInfo server) {
        String variable = variableFor(server.advertisedVersion());
        if (!server.variables().contains(variable)) {
            throw new IllegalStateException("Unknown system variable '" + variable + "'");
        }
        return variable;
    }
}
