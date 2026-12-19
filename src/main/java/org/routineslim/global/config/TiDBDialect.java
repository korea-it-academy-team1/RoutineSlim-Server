package org.routineslim.global.config;

import org.hibernate.LockMode;
import org.hibernate.dialect.DatabaseVersion;
import org.hibernate.dialect.MySQLDialect;
import org.hibernate.dialect.RowLockStrategy;
import org.hibernate.dialect.lock.internal.MySQLLockingSupport;
import org.hibernate.dialect.lock.spi.LockingSupport;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

/**
 * [배포 DB(TiDB) 호환 - 권기쁨] 배포 DB 인 TiDB 용 Hibernate Dialect. application-prod.yml 에서만 쓴다.
 *
 * 문제: @Lock(PESSIMISTIC_WRITE) 조회(아이디 찾기·비밀번호 재설정)가 배포 서버에서만 500 이 났다.
 * 원인: MySQLDialect 는 잠금 쿼리 끝에 "for update of u1_0" 처럼 테이블 별칭(alias)을 붙인다.
 *       MySQL 8 은 별칭을 받아 주지만, TiDB 는 OF 뒤를 실제 테이블 이름으로 읽어서
 *       "Table 'routineslim.u1_0' doesn't exist" 오류를 낸다.
 * 해결: 잠금 방식(RowLockStrategy)을 NONE 으로 바꿔 "of 별칭" 없이 "for update" 만 붙인다.
 *       조회 대상이 테이블 하나라서 잠그는 행은 똑같고, @Lock 을 쓰는 코드는 그대로 둔다.
 *
 * 로컬 개발(MySQL)은 기본 MySQLDialect 를 그대로 쓴다.
 */
public class TiDBDialect extends MySQLDialect {

    public TiDBDialect() {
        super();
    }

    public TiDBDialect(DatabaseVersion version) {
        super(version);
    }

    public TiDBDialect(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public LockingSupport getLockingSupport() {
        return new MySQLLockingSupport(getVersion()) {
            @Override
            public RowLockStrategy getWriteRowLockStrategy() {
                return RowLockStrategy.NONE;
            }

            @Override
            public RowLockStrategy getReadRowLockStrategy() {
                return RowLockStrategy.NONE;
            }
        };
    }

    @Override
    public RowLockStrategy getWriteRowLockStrategy() {
        return RowLockStrategy.NONE;
    }

    @Override
    public RowLockStrategy getReadRowLockStrategy() {
        return RowLockStrategy.NONE;
    }

    @Override
    public RowLockStrategy getLockRowIdentifier(LockMode lockMode) {
        return RowLockStrategy.NONE;
    }
}
