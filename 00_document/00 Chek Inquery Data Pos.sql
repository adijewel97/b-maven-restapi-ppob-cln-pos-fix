
select count(*) lbr,sum(rptag) rptag,  sum(rpbk1) rpbk
from gapura.dpp
where idpel = '111001252850'
--and TGLTRANS = '20250319'
and  kdgerak in ('11','12','13')

select idpel,BLTH, rptag, TGLJTTEMPO, rpbk1, rpbk2, rpbk3, TGLTRANS,jambayar,kdgerak, REFNUM , SREFNUM
from gapura.dpp
where idpel = '111001252850'
--and  kdgerak in ('11','12','13')
--and TGLTRANS = '20250424'
--and blth in ('202502','202501','202412')


update gapura.dpp
set KDPP=null, TGLBAYAR=null, JAMBAYAR=null, KDGERAK='12', TGLTRANS=null, USERID=null, TGLSETTLE=null, REFNUM=null, MERCHANT=null, SREFNUM=null
where idpel = '111001252850'
--and TGLTRANS = '20250428'
and blth in ('202502','202501','202412')


select *
from olap.h2h@link_plngatepost
where idpel = '111001252850'
--and blth in ('202502','202501','202412')

SELECT 
    BLTH, 
    rptag, 
    TGLJTTEMPO, 
    rpbk1, 
    rpbk2, 
    rpbk3, 
    TO_CHAR(SYSDATE, 'YYYYMMDD') AS psysdate, 
    CASE 
        WHEN BLTH = TO_CHAR(SYSDATE, 'YYYYMM') THEN 
            -- Jika bulan tagihan adalah bulan berjalan
            CASE 
                WHEN TO_CHAR(SYSDATE, 'YYYYMMDD') <= 
                     SUBSTR(TGLJTTEMPO, 5, 4) || SUBSTR(TGLJTTEMPO, 3, 2) || SUBSTR(TGLJTTEMPO, 1, 2) 
                THEN 0 
                ELSE rpbk1 
            END
        ELSE 
            -- Jika bulan tagihan bukan bulan berjalan
            CASE 
                WHEN TO_CHAR(SYSDATE, 'YYYYMMDD') <= 
                     SUBSTR(TGLJTTEMPO, 5, 4) || SUBSTR(TGLJTTEMPO, 3, 2) || SUBSTR(TGLJTTEMPO, 1, 2) 
                THEN 0 
                ELSE 
                    CASE 
                        WHEN BLTH = TO_CHAR(ADD_MONTHS(SYSDATE, -1), 'YYYYMM') 
                        THEN rpbk2 
                        ELSE rpbk3 
                    END
            END
    END AS rpbk
FROM gapura.dpp
WHERE idpel = '111001252850'
AND TGLTRANS = '20250319';


SELECT a.*, rowid
FROM GAPURA.CDCMOD_EL_POST_LOG_TRAN a
WHERE CDM_LT_SID = '008CA01'
AND TO_DATE(CDM_LT_LOGGED, 'YYYY-MM-DD HH24:MI:SS') >= TO_DATE('2025-04-23 06:36:57', 'YYYY-MM-DD HH24:MI:SS')
order by CDM_LT_LOGGED


delete GAPURA.CDCMOD_EL_POST_LOG_TRAN a
WHERE CDM_LT_SID = '008CA01'
AND TO_DATE(CDM_LT_LOGGED, 'YYYY-MM-DD HH24:MI:SS') >= TO_DATE('2025-04-23 06:36:57', 'YYYY-MM-DD HH24:MI:SS')

select *
from GAPURA.CDCMOD_EL_POST_TRAN_MAIN
where CDM_TM_SID =  '008CA01'

--delete GAPURA.CDCMOD_EL_POST_TRAN_MAIN
where CDM_TM_SID =  '008CA01'








