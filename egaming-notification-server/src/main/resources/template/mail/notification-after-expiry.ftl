${body}

<br/>

<table class="body-wrap">
    <tbody>
    <tr>
        <td></td>
        <td class="container" width="600">
            <div class="content">
                <table class="main" width="100%" cellpadding="0" cellspacing="0">
                    <tbody>
                    <tr>
                        <td class="content-wrap">
                            <table cellpadding="0" cellspacing="0">
                                <tbody>

                                <#include "../layout/header.ftl">

                                <tr>
                                    <td class="content-block">
                                        <h3>Bill Notice - Expiry</h3>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="content-block">
                                        ${body.emailBody}
                                        <#--reminder from JSS 2 your JSS 2 bill for  is due for payment. please go to www.billsnpay.com/quickpay to pay this bill.-->
                                    </td>
                                </tr>
                                <tr>
                                    <p/>
                                    <p/>
                                    <td class="content-block">
                                        Thanks for choosing Billsnpay.
                                    </td>
                                </tr>
                                </tbody>
                            </table>
                        </td>
                    </tr>
                    </tbody>
                </table>

                <div>
                    Please go to www.billsnpay.com/quickpay to pay this bill.
                    <a href="www.billsnpay.com/quickpay" class="btn btn-primary" target="_top">Make Payment</a>

                </div>

            <#include "layout/footer-mini.ftl">
            </div>
        </td>
        <td></td>
    </tr>
    </tbody>
</table>

<#include "../layout/footer.ftl">