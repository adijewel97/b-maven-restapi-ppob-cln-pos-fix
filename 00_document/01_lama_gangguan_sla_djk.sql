---1) laporan Daftar Lama gangguan DJK
select THBLLAP,  IDPEL_DIL, KODE_INDIKATOR
    , UNITUPI_DIL, NAMA_UNIT_INDUK, UNITAP_DIL, NAMA_UP3, UNITUP_DIL, NAMA_ULP
    , NO_LAPORAN
    , KODE_FEEDER||decode(KODE_FEEDER,'','','/')||NAMA_FEEDER PENYULANG
    , TGL_LAPOR
    , to_char(TGL_LAPOR,'DD-MM-YYYY') TGL_PADAM, to_char(TGL_LAPOR,'HH24:MI:SS') JAM_PADAM
    , to_char(TGL_NYALA,'DD-MM-YYYY') TGL_NYALA, to_char(TGL_NYALA,'HH24:MI:SS') JAM_NYALA
    , FRealToJam(LAMA_PADAM) LAMA_PADAM
    , upper(PENYEBAB_PADAM) PENYEBAB_PADAM
    , upper(TINDAKAN) TINDAKAN
    , (
           select STATUS_TMP
           from ETMP.APKT_SUMBER_GANGGUAN
           where THBLLAP = a.THBLLAP and idpel = a.idpel
           and   KODE_INDIKATOR = a.KODE_INDIKATOR
           and rownum = 1
      ) STATUS_TMP
from ETMP.APKT_SUMBER_GANGGUAN_DETAIL a
where ( THBLLAP, unitupi_dil, unitap_dil, unitup_dil, IDPEL, KODE_INDIKATOR) in
(
    select THBLLAP, unitupi, unitap, unitup, IDPEL, KODE_INDIKATOR
    from ETMP.TRANS_VERIF_GANGGUAN_ETMP
    where substr(THBLLAP,1,4) = :vthbllap
    and idurut in ('10510', '10610')
    and decode(nvl(upper(:vunitupi),'SEMUA'),'SEMUA','1', unitupi)=decode(nvl(upper(:vunitupi),'SEMUA'),'SEMUA','1',:vunitupi)
--    and decode(nvl(upper(:vunitap),'SEMUA'),'SEMUA','1', unitap)=decode(nvl(upper(:vunitap),'SEMUA'),'SEMUA','1',:vunitap)
--    and decode(nvl(upper(:vunitup),'SEMUA'),'SEMUA','1', unitup)=decode(nvl(upper(:vunitup),'SEMUA'),'SEMUA','1',:vunitup)
    and decode(nvl(upper(:vstatus_tmp),'SEMUA'),'SEMUA','1', status_tmp)=decode(nvl(upper(:vstatus_tmp),'SEMUA'),'SEMUA','1',:vstatus_tmp) -- SESUAI TMP  dan MELEBIHI TMP
)
and UPPER(KODE_INDIKATOR) = 'E' -- Lama gangguan
order by IDPEL_DIL, to_char(TGL_LAPOR,'YYYYMMDD');