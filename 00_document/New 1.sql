select *
from ETMP.APP_USERID
where userid like 'ADI%'


select count(*) jml_rec, THBLLAP,sysdate
from ETMP.TRANS_VERIF_GANGGUAN_ETMP
where THBLLAP = '202404'
and UNITUP = '42310'
group by THBLLAP
