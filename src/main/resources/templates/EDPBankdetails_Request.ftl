<#ftl output_format="XML">
<#setting number_format="computer">
<#assign now = _utils.getLocalDateTime()>

<EAI>

  <BR>
    ${_utils.spaces(8)}${data.channelId}
    ${_utils.spaces(84)}
    ${_utils.rightPad(data.svcCode, 15)}
    ${data.bahErrRecoveryReversal!'Y'}
    ${data.bahBusinessDrivenReversal!'Y'}
    ${_utils.rightPad(data.timeoutPeriod!'60', 3)}
    ${_utils.rightPad(data.mqMessageExpPeriod!'55', 3)}
    ${_utils.spaces(330)}
  </BR>

  <SvcRq>
    <ChannelId>${data.channelId}</ChannelId>
    <SvcCode>${data.svcCode}</SvcCode>
    <SvcRqId>${data.svcRqId}</SvcRqId>

    <Timestamp>
      <Year>${now.getYear()}</Year>
      <Month>${now.getMonth().getValue()}</Month>
      <Day>${now.getDayOfMonth()}</Day>
      <Hour>${now.getHour()}</Hour>
      <Minute>${now.getMinute()}</Minute>
      <Second>${now.getSecond()}</Second>
    </Timestamp>

    <TimeoutPeriod>${data.timeoutPeriod}</TimeoutPeriod>
    <ErrRecoveryReversal>${data.errRecoveryReversal}</ErrRecoveryReversal>
    <BusinessDrivenReversal>${data.businessDrivenReversal}</BusinessDrivenReversal>
    <MQExpPeriod>${data.mqExpPeriod}</MQExpPeriod>
  </SvcRq>

  <BIBRq>
    <UserId/>
    <CIFNO/>
    <CompanyId/>
  </BIBRq>

  <SubSvcRq>
    <SubSvc>
      <SubSvcRqHeader>
        <SvcCode>${data.svcCode}</SvcCode>
        <SubSvcSeq>${data.subSvcSeq}</SubSvcSeq>
        <TxnRef>${data.txnRef}</TxnRef>
      </SubSvcRqHeader>

      <SubSvcRqDetail>
        <SubSvcRqHTTPHeader>
          <RequestDateTime>${data.requestDateTime!''}</RequestDateTime>
          <RqId>${data.rqId!''}</RqId>
        </SubSvcRqHTTPHeader>

        <SubSvcRqHTTPBody/>
      </SubSvcRqDetail>
    </SubSvc>
  </SubSvcRq>

</EAI>
