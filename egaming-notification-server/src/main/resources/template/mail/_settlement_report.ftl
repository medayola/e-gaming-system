<#include "../layout/header.ftl">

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

            <h3>BillsNPay Transaction Report for ${headers.settlementDate}</h3>
            <br/>
            <br/>


            <h3>Summary</h3>

            <br/>
            <br/>

            <table class="container" width="700" cellspacing="0" cellpadding="10" border="1">
                    <tr>
                        <th>Biller Name</th>
                        <th>Acc Name</th>
                        <th>Acc Num</th>
                        <th>Bank</th>
                        <th>Settlement Amount (₦)</th>
                    </tr>

            <#list headers.summary as item>
                <tr>
                    <td>${item.billerName}</td>
                    <td>${item.accountName ! "No Account on File"}</td>
                    <td>${item.accountNumber ! "No Account on File"}</td>
                    <td>${item.bank ! "No Account on File"}</td>
                    <td>${item.settlementAmount}</td>
                </tr>
            </#list>


            </table>



            <br/>
            <br/>


            <h3>Transaction Details per Biller</h3>

            <br/>
            <br/>

            <#list headers.transactionDetails as transactionDetail>

                <h3>${transactionDetail.billerName}</h3>

                <br/>
                <br/>


                <table class="container" width="700" cellspacing="0" cellpadding="10" border="1">
                    <tr>
                        <th>Transaction Reference</th>
                        <th>Amt Paid (₦)</th>
                        <th>Customer Name</th>
                        <th>Tran Date</th>
                        <th>Processing fee (₦)</th>
                        <th>CWG revenue (₦)</th>
                        <th>Settlement Amount (₦)</th>
                    </tr>

                <#list transactionDetail.transactions as transaction>

                    <tr>
                        <td>${transaction.transactionReference}</td>
                        <td>${transaction.amountPaid}</td>
                        <td>${transaction.customerName ! "Customer Name"}</td>
                        <td>${transaction.tranDate}</td>
                        <td>${transaction.calculatedProcessingFee}</td>
                        <td>${transaction.cwgRevenue}</td>
                        <td>${transaction.settlementAmount}</td>
                    </tr>

                </#list>

                </table>

                <br/>
                <br/>

                <p><b>Total CWG Revenue From Biller: </b> ₦ ${transactionDetail.totalCwgRevenueFromBiller}</p>
                <p><b>Total Settlement Amount:</b> ₦ ${transactionDetail.totalOwedSettlementAmount}</p>

                <p/>
                <p/>

                <br/>
                <br/>

            </#list>







           <p> Note: this is a system generated email , log on to your account to view more details.</p>

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">