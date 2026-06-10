import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, cleanup } from '@testing-library/vue'
import userEvent from '@testing-library/user-event'
import RechargeDialog from '../RechargeDialog.vue'

function renderComponent(props: { show: boolean; whitelistNames?: string[] }) {
  cleanup()
  return render(RechargeDialog, {
    props: {
      show: props.show,
      whitelistNames: props.whitelistNames ?? ['张三', '李四', '王五']
    }
  })
}

describe('RechargeDialog - 渲染', () => {
  it('show=true 时渲染弹窗', () => {
    renderComponent({ show: true })
    expect(screen.getByText('充值提醒')).toBeInTheDocument()
  })

  it('显示提示文本', () => {
    renderComponent({ show: true })
    expect(screen.getByText('尊敬的加盟商朋友：')).toBeInTheDocument()
    expect(screen.getByText(/由于银行的账号限制/)).toBeInTheDocument()
  })

  it('显示白名单标题', () => {
    renderComponent({ show: true })
    expect(screen.getByText('当前已开通白名单（可打款）的户名：')).toBeInTheDocument()
  })

  it('渲染白名单户名列表', () => {
    renderComponent({ show: true })
    expect(screen.getByText('张三')).toBeInTheDocument()
    expect(screen.getByText('李四')).toBeInTheDocument()
    expect(screen.getByText('王五')).toBeInTheDocument()
  })

  it('渲染银行转账信息', () => {
    renderComponent({ show: true })
    expect(screen.getByText('30206468399680')).toBeInTheDocument()
    expect(screen.getByText('广州市钱大妈农产品有限公司')).toBeInTheDocument()
    expect(screen.getByText('平安银行')).toBeInTheDocument()
    expect(screen.getByText('广州分行营业部')).toBeInTheDocument()
  })

  it('渲染确定按钮', () => {
    renderComponent({ show: true })
    expect(screen.getByText('确定')).toBeInTheDocument()
  })
})

describe('RechargeDialog - 交互', () => {
  it('点击确定按钮 emit update:show false', async () => {
    const { emitted } = renderComponent({ show: true })
    await userEvent.click(screen.getByText('确定'))
    expect(emitted()['update:show'][0]).toEqual([false])
  })
})
