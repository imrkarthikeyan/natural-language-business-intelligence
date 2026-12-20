import { render,screen } from '@testing-library/react'
import { describe,it,expect,vi } from 'vitest'
import BuilderPage from './pages/BuilderPage'

describe('BuilderPage',()=>{
 it('renders prompt and chart controls',()=>{
  render(<BuilderPage/>)
  expect(screen.getByPlaceholderText(/Ask anything/i)).toBeTruthy()
  expect(screen.getByRole('button',{name:/Generate Dashboard/i}).disabled).toBe(true)
 })
})
