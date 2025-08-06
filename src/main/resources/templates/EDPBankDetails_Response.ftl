<#setting number_format="computer">
{
  "subSvcRsHTTPBody": [
    <#list (res.EAI.SubSvcRs.SubSvc.SubSvcRsDetail.SubSvcRsHTTPBody.participants)![] as banks>
    {
      "name": "${(banks.name[0])!''}",
      "bic": "${(banks.bic[0])!''}",
      "status": "${(banks.status[0])!''}",
      "description": "${(banks.description[0])!''}",
      "lastUpdate": "${(banks.lastUpdate[0])!''}"
    }<#if banks_has_next>,</#if>
    </#list>
  ]
}
