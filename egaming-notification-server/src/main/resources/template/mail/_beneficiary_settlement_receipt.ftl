<#include "layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Settlement Report for ${headers.settlementDate}</div>
        <br>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>

            <h3>Lagos Digitalized Compulsory Insurance Settlement Receipt for ${headers.settlementDate}</h3>
            <br/>
            <br/>


            <#list headers.transactionDetails as transactionDetail>

                <h3>${transactionDetail.billerName}</h3>

                <br/>
                <br/>


                <table class="container" width="700" cellspacing="0" cellpadding="10" border="1">
                    <tr>
                        <th>Transaction Reference</th>
                        <th>Customer Name</th>
                        <th>Tran Date</th>
                        <th>Switch Charges (₦)</th>
                        <th>Settlement Amount (₦)</th>
                    </tr>

                <#list transactionDetail.transactions as transaction>

                    <tr>
                        <td>${transaction.transactionReference}</td>
                        <td>${transaction.customerName ! "Customer Name"}</td>
                        <td>${transaction.tranDate}</td>
                        <td>${transaction.calculatedProcessingFee}</td>
                        <td>${transaction.settlementAmount}</td>
                    </tr>

                </#list>

                </table>

                <br/>
                <br/>

                <p><b>Total Settlement Amount:</b> ₦ ${transactionDetail.totalOwedSettlementAmount}</p>

                <p/>
                <p/>

                <br/>
                <br/>

            </#list>

        <#include "layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "layout/footer.ftl">