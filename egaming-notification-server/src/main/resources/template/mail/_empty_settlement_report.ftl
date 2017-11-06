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

            <p>No Transactions were made on the platform today</p>

            <br/>
            <br/>


           <p> Note: this is a system generated email , log on to your account to view more details.</p>

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">